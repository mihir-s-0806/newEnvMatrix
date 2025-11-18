package com.amex.identityops;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
public class IdentityOpsApplication {
    private static final Logger logger = LoggerFactory.getLogger(IdentityOpsApplication.class);
    public static void main(String[] args) {
        logger.info("Application is starting...");
        SpringApplication.run(IdentityOpsApplication.class, args);
    }
}
