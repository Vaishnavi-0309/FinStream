package com.example.PayLedger.service;

import com.example.PayLedger.dto.FraudAlertEvent;
import com.example.PayLedger.entity.FraudAlert;
import com.example.PayLedger.entity.Ledger;
import com.example.PayLedger.entity.User;
import com.example.PayLedger.exception.FraudException;
import com.example.PayLedger.repository.FraudAlertRepository;
import com.example.PayLedger.repository.TransactionRepository;
import com.example.PayLedger.repository.UserRepository;
import com.example.PayLedger.service.kafka.KafkaProducerService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FraudDetectionService {

    private static final Logger log = LoggerFactory.getLogger(FraudDetectionService.class);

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

    @Autowired
    TransactionRepository transactionRepository;

    public void evaluate(String accountNumber, String transactionType, double amount) {
        String fraudReason = null;

        /* Case 1: High-value transaction */
        if (amount >= thresholdAmount) {
            fraudReason = "Transaction amount ₹" + amount +
                    " exceeds allowed limit of ₹" + thresholdAmount;
        }

        /* Case 2: Velocity check - too many transactions in short window */
        if (fraudReason == null) {
            LocalDateTime windowStart = LocalDateTime.now()
                    .minusSeconds(velocityWindowSeconds);

            //  Count ALL recent transactions (not just fraud alerts)
            List<Ledger> recentTransactions = transactionRepository
                    .findByAccountAccountNumberAndTransactionDateAfter(
                            accountNumber, windowStart
                    );

            if (recentTransactions.size() >= velocityMaxTransactions) {
                fraudReason = "Suspicious activity: " + recentTransactions.size() +
                        " flagged transactions in " + velocityWindowSeconds + " seconds";
            }
        }

        /* If fraud detected (either case), save + publish + throw */
        if (fraudReason != null) {

            // 1. Save alert to DB
            FraudAlert alert = FraudAlert.builder()
                    .accountNumber(accountNumber)
                    .transactionType(transactionType)
                    .amount(amount)
                    .reason(fraudReason)
                    .detectedAt(LocalDateTime.now())
                    .status("BLOCKED")
                    .build();
            fraudAlertRepository.save(alert);

            // 2. Publish Kafka event (ONE TIME for both cases)
            User user = userRepository.findByAccountNumber(accountNumber);
            FraudAlertEvent event = FraudAlertEvent.builder()
                    .accountNumber(accountNumber)
                    .transactionType(transactionType)
                    .amount(amount)
                    .reason(fraudReason)
                    .detectedAt(LocalDateTime.now())
                    .email(user != null ? user.getEmail() : "unknown")
                    .build();

            publishFraudAlertWithCircuitBreaker(event);

            // 3. Block the transaction
            throw new FraudException(fraudReason);
        }
    }

    @CircuitBreaker(name = "kafkaFraudPublisher", fallbackMethod = "fraudAlertFallback")
    public void publishFraudAlertWithCircuitBreaker(FraudAlertEvent event) {
        kafkaProducerService.publishFraudAlert(event);
    }

    // Fallback — called when circuit is OPEN or Kafka call fails
    public void fraudAlertFallback(FraudAlertEvent event, Throwable t) {
        log.warn("Circuit breaker OPEN: Kafka unavailable. Fraud alert saved to DB only. " +
                        "Account: {}, Reason: {}, Error: {}",
                event.getAccountNumber(), event.getReason(), t.getMessage());
        // Alert is already saved to DB above — transaction will still be blocked
        // Kafka notification is skipped gracefully
    }
}