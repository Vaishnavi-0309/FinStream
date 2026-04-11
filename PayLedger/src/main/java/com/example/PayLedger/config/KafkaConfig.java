package com.example.PayLedger.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public NewTopic fraudAlertTopic(){
        return TopicBuilder.name("fraud-alerts")
                .partitions(1)
                .replicas(1)
                .build();
    }
}
