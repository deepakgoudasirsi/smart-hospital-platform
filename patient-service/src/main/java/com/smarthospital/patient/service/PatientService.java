package com.smarthospital.patient.service;

import com.smarthospital.common.events.EventTypes;
import com.smarthospital.common.exception.ResourceNotFoundException;
import com.smarthospital.patient.dto.PatientRequest;
import com.smarthospital.patient.entity.Insurance;
import com.smarthospital.patient.entity.MedicalRecord;
import com.smarthospital.patient.entity.Patient;
import com.smarthospital.patient.repository.InsuranceRepository;
import com.smarthospital.patient.repository.MedicalRecordRepository;
import com.smarthospital.patient.repository.PatientRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class PatientService {

    private static final String CACHE_PREFIX = "patient:";
    private static final String EVENTS_TOPIC = "hospital.patient.events";

    private final PatientRepository patientRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final InsuranceRepository insuranceRepository;
    private final StringRedisTemplate redisTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PatientService(
            PatientRepository patientRepository,
            MedicalRecordRepository medicalRecordRepository,
            InsuranceRepository insuranceRepository,
            StringRedisTemplate redisTemplate,
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.patientRepository = patientRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.insuranceRepository = insuranceRepository;
        this.redisTemplate = redisTemplate;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public Patient register(PatientRequest request) {
        Patient patient = new Patient();
        mapRequest(patient, request);
        patient = patientRepository.save(patient);

        redisTemplate.opsForValue().set(CACHE_PREFIX + patient.getId(), patient.getEmail(), Duration.ofHours(1));

        kafkaTemplate.send(EVENTS_TOPIC, Map.of(
                "event", EventTypes.PATIENT_REGISTERED,
                "patientId", patient.getId(),
                "email", patient.getEmail()
        ));

        return patient;
    }

    public Patient getById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + id));
    }

    public List<Patient> getAll() {
        return patientRepository.findAll();
    }

    @Transactional
    public Patient update(Long id, PatientRequest request) {
        Patient patient = getById(id);
        mapRequest(patient, request);
        return patientRepository.save(patient);
    }

    public List<MedicalRecord> getMedicalHistory(Long patientId) {
        getById(patientId);
        return medicalRecordRepository.findByPatientIdOrderByRecordDateDesc(patientId);
    }

    @Transactional
    public MedicalRecord addMedicalRecord(MedicalRecord record) {
        getById(record.getPatientId());
        return medicalRecordRepository.save(record);
    }

    @Transactional
    public Insurance addInsurance(Insurance insurance) {
        getById(insurance.getPatientId());
        return insuranceRepository.save(insurance);
    }

    public List<Insurance> getInsurance(Long patientId) {
        return insuranceRepository.findByPatientId(patientId);
    }

    @Transactional
    public Insurance updateInsurance(Long patientId, Long insuranceId, Insurance updated) {
        getById(patientId);
        Insurance insurance = insuranceRepository.findById(insuranceId)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance not found: " + insuranceId));
        insurance.setProviderName(updated.getProviderName());
        insurance.setPolicyNumber(updated.getPolicyNumber());
        insurance.setGroupNumber(updated.getGroupNumber());
        insurance.setValidFrom(updated.getValidFrom());
        insurance.setValidTo(updated.getValidTo());
        insurance.setCoveragePercent(updated.getCoveragePercent());
        return insuranceRepository.save(insurance);
    }

    @Transactional
    public void deleteInsurance(Long patientId, Long insuranceId) {
        getById(patientId);
        Insurance insurance = insuranceRepository.findById(insuranceId)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance not found: " + insuranceId));
        insuranceRepository.delete(insurance);
    }

    public Patient getContactInfo(Long patientId) {
        return getById(patientId);
    }

    private void mapRequest(Patient patient, PatientRequest request) {
        patient.setUserId(request.userId());
        patient.setFirstName(request.firstName());
        patient.setLastName(request.lastName());
        patient.setEmail(request.email());
        patient.setPhone(request.phone());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender());
        patient.setBloodGroup(request.bloodGroup());
        patient.setAddress(request.address());
        patient.setEmergencyContact(request.emergencyContact());
        patient.setEmergencyPhone(request.emergencyPhone());
    }
}
