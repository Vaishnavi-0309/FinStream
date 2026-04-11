package com.example.PayLedger.repository;

import com.example.PayLedger.entity.FraudAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FraudAlertRepository extends JpaRepository<FraudAlert,Long> {
    // Used for velocity check — find recent transactions by account
    List<FraudAlert> findByAccountNumberAndDetectedAtAfter(
            String accountNumber, LocalDateTime after
    );
}
