package com.klanvend.ironbanking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class IronBankingApplication {

    public static void main(String[] args) {
        SpringApplication.run(IronBankingApplication.class, args);
    }

}
