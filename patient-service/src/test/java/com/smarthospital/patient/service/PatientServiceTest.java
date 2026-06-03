package com.smarthospital.patient.service;

import com.smarthospital.common.exception.ResourceNotFoundException;
import com.smarthospital.patient.dto.PatientRequest;
import com.smarthospital.patient.entity.Patient;
import com.smarthospital.patient.repository.InsuranceRepository;
import com.smarthospital.patient.repository.MedicalRecordRepository;
import com.smarthospital.patient.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.kafka.core.KafkaTemplate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock private PatientRepository patientRepository;
    @Mock private MedicalRecordRepository medicalRecordRepository;
    @Mock private InsuranceRepository insuranceRepository;
    @Mock private StringRedisTemplate redisTemplate;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;
    @Mock private ValueOperations<String, String> valueOps;

    @InjectMocks private PatientService patientService;

    @Test
    void register_persistsAndCaches() {
        when(patientRepository.save(any(Patient.class))).thenAnswer(inv -> {
            Patient p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });
        when(redisTemplate.opsForValue()).thenReturn(valueOps);

        PatientRequest request = new PatientRequest(
                null, "John", "Doe", "john@test.com", "+1", null, null, null, null, null, null);

        Patient result = patientService.register(request);

        assertEquals(10L, result.getId());
        assertEquals("John", result.getFirstName());
        verify(kafkaTemplate).send(eq("hospital.patient.events"), any());
    }

    @Test
    void getById_notFound() {
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> patientService.getById(99L));
    }
}
