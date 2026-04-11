package com.example.PayLedger.service.kafka;

import com.example.PayLedger.dto.FraudAlertEvent;
import com.example.PayLedger.service.interf.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    @Autowired
    private EmailService emailService;

    @KafkaListener(topics="fraud-alerts",groupId = "fraud-alert-group")
    public void consumerFraudAlert(FraudAlertEvent event){
        emailService.sendFraudAlertEmail(event);
    }
}
