package com.example.PayLedger.repository;

import com.example.PayLedger.dto.TransactionDetailsDto;
import com.example.PayLedger.entity.Account;
import com.example.PayLedger.entity.Ledger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Ledger,Long> {

    List<Ledger> findByAccount(Account account);

    @Query("SELECT new com.example.PayLedger.dto.TransactionDetailsDto(c.accountHolderName, l.transactionType," +
            "l.amount, l.transactionDate)" +
            "FROM Ledger l" +
            " JOIN l.counterpart c" +
            " WHERE l.account.accountNumber=:accountNumber"+
            " ORDER BY l.transactionDate DESC")
    List<TransactionDetailsDto> findTransactionByAccountNumber(@Param("accountNumber") String accountNumber);

    List<Ledger> findByAccountAccountNumberAndTransactionDateAfter(String accountNumber, LocalDateTime windowStart);
}
