package com.smarthospital.patient.config;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import java.util.concurrent.CompletableFuture;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@Configuration
@Profile("local")
public class LocalDevConfig {

    @Bean
    StringRedisTemplate stringRedisTemplate() {
        StringRedisTemplate template = mock(StringRedisTemplate.class);
        when(template.opsForValue()).thenReturn(mock(ValueOperations.class));
        return template;
    }

    @Bean
    @SuppressWarnings("unchecked")
    KafkaTemplate<String, Object> kafkaTemplate() {
        KafkaTemplate<String, Object> template = mock(KafkaTemplate.class);
        RecordMetadata metadata = new RecordMetadata(new TopicPartition("local", 0), 0, 0, 0, 0, 0);
        SendResult<String, Object> result = new SendResult<>(new ProducerRecord<>("local", "k", "v"), metadata);
        when(template.send(anyString(), any())).thenReturn(CompletableFuture.completedFuture(result));
        return template;
    }
}
