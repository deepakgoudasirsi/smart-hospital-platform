package com.smarthospital.notification.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.javamail.JavaMailSender;

import static org.mockito.Mockito.mock;

@Configuration
@Profile("local")
public class LocalDevConfig {

    @Bean
    JavaMailSender javaMailSender() {
        return mock(JavaMailSender.class);
    }
}
