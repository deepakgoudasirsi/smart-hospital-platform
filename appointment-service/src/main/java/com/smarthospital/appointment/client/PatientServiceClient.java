package com.smarthospital.appointment.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class PatientServiceClient {

    private static final Logger log = LoggerFactory.getLogger(PatientServiceClient.class);

    private final RestTemplate restTemplate;
    private final String patientServiceUrl;

    public PatientServiceClient(
            RestTemplate restTemplate,
            @Value("${patient.service.url:http://localhost:8082}") String patientServiceUrl) {
        this.restTemplate = restTemplate;
        this.patientServiceUrl = patientServiceUrl;
    }

    @SuppressWarnings("unchecked")
    public Map<String, String> getPatientContact(Long patientId) {
        try {
            var response = restTemplate.getForObject(
                    patientServiceUrl + "/api/patients/" + patientId + "/contact",
                    Map.class);
            if (response != null && Boolean.TRUE.equals(response.get("success"))) {
                return (Map<String, String>) response.get("data");
            }
        } catch (Exception e) {
            log.warn("Could not fetch patient contact for {}: {}", patientId, e.getMessage());
        }
        return Map.of("email", "", "phone", "");
    }

    public boolean isWithinDoctorSchedule(Long doctorId, String dateTime) {
        try {
            var response = restTemplate.getForObject(
                    patientServiceUrl + "/api/doctors/" + doctorId + "/schedule/check?dateTime=" + dateTime,
                    Map.class);
            if (response != null && response.get("data") instanceof Map<?, ?> data) {
                return Boolean.TRUE.equals(data.get("withinSchedule"));
            }
        } catch (Exception e) {
            log.warn("Schedule check skipped for doctor {}: {}", doctorId, e.getMessage());
            return true;
        }
        return true;
    }
}
