package com.smarthospital.pharmacy.pattern;

import com.smarthospital.common.events.EventTypes;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class KafkaStockObserver implements StockObserver {

    private static final String TOPIC = "hospital.pharmacy.events";
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaStockObserver(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void onLowStock(String sku, String name, int currentStock, int reorderLevel) {
        kafkaTemplate.send(TOPIC, Map.of(
                "event", EventTypes.STOCK_LOW,
                "sku", sku,
                "name", name,
                "currentStock", currentStock,
                "reorderLevel", reorderLevel
        ));
    }
}
