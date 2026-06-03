package com.smarthospital.auth.service;

import com.smarthospital.auth.dto.LoginRequest;
import com.smarthospital.auth.dto.RegisterRequest;
import com.smarthospital.auth.entity.User;
import com.smarthospital.auth.repository.UserRepository;
import com.smarthospital.auth.security.JwtService;
import com.smarthospital.common.enums.Role;
import com.smarthospital.common.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private StringRedisTemplate redisTemplate;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;
    @Mock private ValueOperations<String, String> valueOps;

    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                "SmartHospitalSecretKeyForJWTTokenGenerationMustBe256BitsLong!!",
                3600000,
                86400000);
        authService = new AuthService(
                userRepository, passwordEncoder, jwtService,
                authenticationManager, redisTemplate, kafkaTemplate);
    }

    @Test
    void register_success() {
        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(redisTemplate.opsForValue()).thenReturn(valueOps);

        RegisterRequest request = new RegisterRequest(
                "new@test.com", "password123", "Jane", "Doe", "+123", Set.of(Role.PATIENT));

        var response = authService.register(request);

        assertNotNull(response.accessToken());
        assertEquals("new@test.com", response.email());
        verify(kafkaTemplate).send(eq("hospital.user.events"), any());
    }

    @Test
    void register_duplicateEmail_throws() {
        when(userRepository.existsByEmail("exists@test.com")).thenReturn(true);

        RegisterRequest request = new RegisterRequest(
                "exists@test.com", "password123", "Jane", "Doe", null, null);

        assertThrows(BusinessException.class, () -> authService.register(request));
    }

    @Test
    void login_success() {
        User user = new User();
        user.setId(1L);
        user.setEmail("user@test.com");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setRoles(Set.of(Role.PATIENT));

        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(redisTemplate.opsForValue()).thenReturn(valueOps);

        var response = authService.login(new LoginRequest("user@test.com", "password123"));

        assertEquals("Bearer", response.tokenType());
        verify(authenticationManager).authenticate(any());
    }
}
