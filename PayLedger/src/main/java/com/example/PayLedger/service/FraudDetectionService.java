package com.example.PayLedger.service;

import com.example.PayLedger.dto.FraudAlertEvent;
import com.example.PayLedger.entity.FraudAlert;
import com.example.PayLedger.entity.User;
import com.example.PayLedger.exception.FraudException;
import com.example.PayLedger.repository.FraudAlertRepository;
import com.example.PayLedger.repository.UserRepository;
import com.example.PayLedger.service.kafka.KafkaProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FraudDetectionService {

    @Value("${fraud.detection.threshold-amount}")
    private double thresholdAmount;

    @Value("${fraud.detection.velocity-max-transactions}")
    private int velocityMaxTransactions;

    @Value("${fraud.detection.velocity-window-seconds}")
    private int velocityWindowSeconds;

    @Autowired
    private FraudAlertRepository fraudAlertRepository;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Autowired
    private UserRepository userRepository;

    public void evaluate(String accountNumber,String transactionType,double amount){
        String fraudReason=null;

        /*Case-1 : High-value transaction */
        if(amount >= thresholdAmount){
            fraudReason="Transaction amount ₹"+amount+" exceeds allowed limit of ₹"+thresholdAmount;
        }

        /*Case-2 : Velocity check - too many transactions in short window*/
        if(fraudReason==null){
            LocalDateTime windowStart=LocalDateTime.now()
                    .minusSeconds(velocityWindowSeconds);
            List<FraudAlert> recentAlerts = fraudAlertRepository.findByAccountNumberAndDetectedAtAfter(accountNumber,windowStart);

            if(recentAlerts.size()>=velocityMaxTransactions){
                fraudReason= "Suspicious activity: " + recentAlerts.size() +
                        " flagged transactions in " + velocityWindowSeconds + " seconds";
            }
        }

        if(fraudReason !=null){
            /* Save alert to DB */
            FraudAlert alert=FraudAlert.builder()
                    .accountNumber(accountNumber)
                    .transactionType(transactionType)
                    .amount(amount)
                    .reason(fraudReason)
                    .detectedAt(LocalDateTime.now())
                    .status("BLOCKED")
                    .build();
            fraudAlertRepository.save(alert);
        }

        /* Publish Kafka event */
        User user =userRepository.findByAccountNumber(accountNumber);
        FraudAlertEvent event=FraudAlertEvent.builder()
                .accountNumber(accountNumber)
                .transactionType(transactionType)
                .amount(amount)
                .reason(fraudReason)
                .detectedAt(LocalDateTime.now())
                .email(user !=null ? user.getEmail() : "unknown")
                .build();
        kafkaProducerService.publishFraudAlert(event);

        /* Block transaction */
        throw new FraudException(fraudReason);
    }

}
