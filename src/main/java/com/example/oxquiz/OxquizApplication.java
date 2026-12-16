package com.example.oxquiz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class OxquizApplication {
    public static void main(String[] args) {
        SpringApplication.run(OxquizApplication.class, args);
    }
}
