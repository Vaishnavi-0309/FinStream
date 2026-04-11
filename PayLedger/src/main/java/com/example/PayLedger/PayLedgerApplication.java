package com.example.PayLedger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class PayLedgerApplication {

	public static void main(String[] args) {
		SpringApplication.run(PayLedgerApplication.class, args);
	}

}
