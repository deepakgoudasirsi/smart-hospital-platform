package com.smarthospital.auth.service;

import com.smarthospital.auth.dto.AuthResponse;
import com.smarthospital.auth.dto.LoginRequest;
import com.smarthospital.auth.dto.RegisterRequest;
import com.smarthospital.auth.entity.User;
import com.smarthospital.auth.repository.UserRepository;
import com.smarthospital.auth.security.JwtService;
import com.smarthospital.common.enums.Role;
import com.smarthospital.common.exception.BusinessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.util.HashSet;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final String REFRESH_PREFIX = "refresh:";
    private static final String USER_EVENTS_TOPIC = "hospital.user.events";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final StringRedisTemplate redisTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            StringRedisTemplate redisTemplate,
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.redisTemplate = redisTemplate;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email already registered");
        }

        User user = new User();
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPhone(request.phone());

        var roles = request.roles() != null && !request.roles().isEmpty()
                ? request.roles()
                : new HashSet<>(java.util.Set.of(Role.PATIENT));
        user.setRoles(roles);

        user = userRepository.save(user);

        kafkaTemplate.send(USER_EVENTS_TOPIC, Map.of(
                "event", "user.registered",
                "userId", user.getId(),
                "email", user.getEmail(),
                "roles", roles.stream().map(Enum::name).collect(Collectors.toSet())
        ));

        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException("Invalid credentials"));

        return buildAuthResponse(user);
    }

    public AuthResponse refresh(String refreshToken) {
        String cached = redisTemplate.opsForValue().get(REFRESH_PREFIX + refreshToken);
        if (cached == null) {
            throw new BusinessException("Invalid or expired refresh token");
        }

        String email = jwtService.extractEmail(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("User not found"));

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String rolesStr = user.getRoles().stream()
                .map(Enum::name)
                .collect(Collectors.joining(","));

        String accessToken = jwtService.generateAccessToken(user.getEmail(), user.getId(), rolesStr);
        String refreshToken = jwtService.generateRefreshToken(user.getEmail(), user.getId());

        redisTemplate.opsForValue().set(
                REFRESH_PREFIX + refreshToken,
                user.getEmail(),
                Duration.ofDays(7));

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                user.getId(),
                user.getEmail(),
                user.getFirstName() + " " + user.getLastName(),
                user.getRoles()
        );
    }
}
