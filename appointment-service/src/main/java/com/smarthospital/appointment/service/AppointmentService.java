package com.smarthospital.appointment.service;

import com.smarthospital.appointment.client.PatientServiceClient;
import com.smarthospital.appointment.dto.AppointmentRequest;
import com.smarthospital.appointment.entity.Appointment;
import com.smarthospital.appointment.entity.WaitingListEntry;
import com.smarthospital.appointment.pattern.SchedulingStrategyFactory;
import com.smarthospital.appointment.repository.AppointmentRepository;
import com.smarthospital.appointment.repository.WaitingListRepository;
import com.smarthospital.common.enums.AppointmentStatus;
import com.smarthospital.common.enums.AppointmentType;
import com.smarthospital.common.events.EventTypes;
import com.smarthospital.common.exception.BusinessException;
import com.smarthospital.common.exception.ResourceNotFoundException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class AppointmentService {

    private static final String EVENTS_TOPIC = "hospital.appointment.events";
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    private final AppointmentRepository appointmentRepository;
    private final WaitingListRepository waitingListRepository;
    private final SchedulingStrategyFactory strategyFactory;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final PatientServiceClient patientServiceClient;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            WaitingListRepository waitingListRepository,
            SchedulingStrategyFactory strategyFactory,
            KafkaTemplate<String, Object> kafkaTemplate,
            PatientServiceClient patientServiceClient) {
        this.appointmentRepository = appointmentRepository;
        this.waitingListRepository = waitingListRepository;
        this.strategyFactory = strategyFactory;
        this.kafkaTemplate = kafkaTemplate;
        this.patientServiceClient = patientServiceClient;
    }

    @Transactional
    public Appointment book(AppointmentRequest request) {
        AppointmentType type = request.type() != null ? request.type() : AppointmentType.IN_PERSON;
        int duration = request.durationMinutes() > 0 ? request.durationMinutes() : 30;

        LocalDateTime start = request.scheduledAt().minusHours(1);
        LocalDateTime end = request.scheduledAt().plusHours(2);
        List<Appointment> existing = appointmentRepository.findDoctorSchedule(
                request.doctorId(), start, end);

        if (!patientServiceClient.isWithinDoctorSchedule(request.doctorId(), request.scheduledAt().toString())) {
            throw new BusinessException("Selected time is outside doctor's scheduled availability");
        }

        var strategy = strategyFactory.getStrategy(type);
        if (!strategy.isSlotAvailable(request.doctorId(), request.scheduledAt(), duration, existing)) {
            throw new BusinessException("Selected time slot is not available");
        }

        Appointment appointment = new Appointment();
        appointment.setPatientId(request.patientId());
        appointment.setDoctorId(request.doctorId());
        appointment.setScheduledAt(request.scheduledAt());
        appointment.setDurationMinutes(duration);
        appointment.setType(type);
        appointment.setReason(request.reason());
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        if (type == AppointmentType.TELEMEDICINE) {
            appointment.setMeetingUrl("https://telemed.smarthospital.local/room/" + UUID.randomUUID());
        }

        appointment = appointmentRepository.save(appointment);
        publishEvent(EventTypes.APPOINTMENT_BOOKED, appointment);
        return appointment;
    }

    public Appointment getById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
    }

    @Transactional
    public Appointment cancel(Long id, String reason) {
        Appointment appointment = getById(id);
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BusinessException("Appointment already cancelled");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setNotes(reason);
        appointment = appointmentRepository.save(appointment);
        publishEvent(EventTypes.APPOINTMENT_CANCELLED, appointment);

        Long doctorId = appointment.getDoctorId();
        CompletableFuture.runAsync(() -> processWaitingList(doctorId), executor);
        return appointment;
    }

    @Transactional
    public Appointment reschedule(Long id, LocalDateTime newTime) {
        Appointment appointment = getById(id);
        AppointmentRequest check = new AppointmentRequest(
                appointment.getPatientId(),
                appointment.getDoctorId(),
                newTime,
                appointment.getDurationMinutes(),
                appointment.getType(),
                appointment.getReason());

        cancelSlotValidation(appointment);
        bookValidation(check);

        appointment.setScheduledAt(newTime);
        appointment.setStatus(AppointmentStatus.RESCHEDULED);
        appointment = appointmentRepository.save(appointment);
        publishEvent(EventTypes.APPOINTMENT_RESCHEDULED, appointment);
        return appointment;
    }

    @Transactional
    public WaitingListEntry addToWaitingList(WaitingListEntry entry) {
        return waitingListRepository.save(entry);
    }

    public List<WaitingListEntry> getWaitingList(Long doctorId) {
        return waitingListRepository.findByDoctorIdOrderByPriorityDescCreatedAtAsc(doctorId);
    }

    @Transactional
    public Appointment completeTelemedicine(Long id, String prescription, LocalDateTime followUp) {
        Appointment appointment = getById(id);
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setPrescriptionSummary(prescription);
        appointment.setFollowUpDate(followUp);
        appointment = appointmentRepository.save(appointment);

        publishEvent(EventTypes.PRESCRIPTION_ISSUED, appointment);
        return appointment;
    }

    public List<Appointment> getByPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    public List<Appointment> getByDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    public List<Appointment> getConsultationHistory(Long doctorId) {
        return appointmentRepository.findByDoctorIdAndStatusOrderByScheduledAtDesc(
                doctorId, AppointmentStatus.COMPLETED);
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void sendDailyReminders() {
        LocalDateTime start = LocalDateTime.now().withHour(0).withMinute(0);
        LocalDateTime end = start.plusDays(1);
        appointmentRepository.findAll().stream()
                .filter(a -> a.getScheduledAt().isAfter(start) && a.getScheduledAt().isBefore(end))
                .filter(a -> a.getStatus() == AppointmentStatus.SCHEDULED || a.getStatus() == AppointmentStatus.CONFIRMED)
                .forEach(a -> kafkaTemplate.send(EVENTS_TOPIC, Map.of(
                        "event", "appointment.reminder",
                        "appointmentId", a.getId(),
                        "patientId", a.getPatientId(),
                        "scheduledAt", a.getScheduledAt().toString()
                )));
    }

    private void processWaitingList(Long doctorId) {
        waitingListRepository.findByDoctorIdOrderByPriorityDescCreatedAtAsc(doctorId).stream()
                .filter(e -> !e.isNotified())
                .findFirst()
                .ifPresent(e -> {
                    e.setNotified(true);
                    waitingListRepository.save(e);
                    kafkaTemplate.send(EVENTS_TOPIC, Map.of(
                            "event", "waitinglist.slot.available",
                            "patientId", e.getPatientId(),
                            "doctorId", doctorId
                    ));
                });
    }

    private void bookValidation(AppointmentRequest request) {
        LocalDateTime start = request.scheduledAt().minusHours(1);
        LocalDateTime end = request.scheduledAt().plusHours(2);
        List<Appointment> existing = appointmentRepository.findDoctorSchedule(request.doctorId(), start, end);
        AppointmentType type = request.type() != null ? request.type() : AppointmentType.IN_PERSON;
        if (!strategyFactory.getStrategy(type).isSlotAvailable(
                request.doctorId(), request.scheduledAt(), request.durationMinutes(), existing)) {
            throw new BusinessException("Selected time slot is not available");
        }
    }

    private void cancelSlotValidation(Appointment appointment) { /* slot freed on cancel */ }

    private void publishEvent(String eventType, Appointment appointment) {
        Map<String, String> contact = patientServiceClient.getPatientContact(appointment.getPatientId());
        kafkaTemplate.send(EVENTS_TOPIC, Map.of(
                "event", eventType,
                "appointmentId", appointment.getId(),
                "patientId", appointment.getPatientId(),
                "doctorId", appointment.getDoctorId(),
                "scheduledAt", appointment.getScheduledAt().toString(),
                "type", appointment.getType().name(),
                "patientEmail", contact.getOrDefault("email", ""),
                "patientPhone", contact.getOrDefault("phone", "")
        ));
    }
}
