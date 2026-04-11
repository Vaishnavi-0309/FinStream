package com.example.PayLedger.service.kafka;

import com.example.PayLedger.dto.FraudAlertEvent;
import org.apache.kafka.common.protocol.types.Field;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private static final String TOPIC="fraud-alerts";

    @Autowired
    private KafkaTemplate<String, FraudAlertEvent> kafkaTemplate;

    public void publishFraudAlert(FraudAlertEvent event){
        kafkaTemplate.send(TOPIC,event.getAccountNumber(),event);
//        System.out.println("Fraud alert published to Kafka: " + event.getAccountNumber());
    }
}
