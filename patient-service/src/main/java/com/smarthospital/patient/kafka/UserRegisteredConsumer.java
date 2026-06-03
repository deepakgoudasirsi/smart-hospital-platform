package com.smarthospital.patient.kafka;

import com.smarthospital.common.enums.Role;
import com.smarthospital.patient.dto.PatientRequest;
import com.smarthospital.patient.repository.PatientRepository;
import com.smarthospital.patient.service.PatientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.Set;

@Component
@org.springframework.context.annotation.Profile("!local")
public class UserRegisteredConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserRegisteredConsumer.class);

    private final PatientService patientService;
    private final PatientRepository patientRepository;

    public UserRegisteredConsumer(PatientService patientService, PatientRepository patientRepository) {
        this.patientService = patientService;
        this.patientRepository = patientRepository;
    }

    @KafkaListener(topics = "hospital.user.events", groupId = "patient-service")
    @SuppressWarnings("unchecked")
    public void onUserRegistered(Map<String, Object> event) {
        if (!"user.registered".equals(String.valueOf(event.get("event")))) {
            return;
        }
        Object rolesObj = event.get("roles");
        if (rolesObj instanceof Set<?> roles && !roles.contains(Role.PATIENT.name())) {
            return;
        }
        String email = String.valueOf(event.get("email"));
        if (patientRepository.findByEmail(email).isPresent()) {
            return;
        }
        Long userId = event.get("userId") != null ? ((Number) event.get("userId")).longValue() : null;
        log.info("Auto-creating patient profile for user {}", userId);
        patientService.register(new PatientRequest(
                userId,
                "Patient",
                "User",
                email,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        ));
    }
}
