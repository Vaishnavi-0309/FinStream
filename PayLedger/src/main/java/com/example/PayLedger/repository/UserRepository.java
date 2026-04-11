package com.example.PayLedger.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.PayLedger.entity.User;


@Repository
public interface UserRepository extends JpaRepository<User,Long> {

    Boolean existsByEmail(String email);
    Boolean existsByAccountNumber(String accountNumber);
    User findByAccountNumber(String accountNumber);
    User findByPhoneNumber(String phoneNumber);
    void deleteByAccountNumber(String accountNumber);

    User findByEmail(String email);
}