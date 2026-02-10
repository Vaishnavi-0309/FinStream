package com.example.PayLedger.model;

import ch.qos.logback.classic.spi.LoggingEventVO;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name="UserInfo")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String firstName;
    @Column(nullable = false)
    private String lastName;
    //    private String userName;
    private String gender;
    private String address;
    private String state;
    @Column(unique = true,nullable = false)
    private String accountNumber;
    private Double accountBalance;
    @Column(unique = true,nullable = false)
    private String email;
    @Column(nullable = false)
    private String phoneNumber;
    private String password;
    private String status;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime modifiedAt;

    private LocalDateTime passwordExpiration;

    @OneToMany(mappedBy = "user",cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Account> accounts;

    public long getDaysUntilExpiration()
    {
        LocalDateTime expiryDate = passwordExpiration;
        return Duration.between(LocalDateTime.now(), expiryDate).toDays();
    }
}
