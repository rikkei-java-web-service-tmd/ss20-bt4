package com.re.elearning_security_streamapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ELearningSecurityStreamApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ELearningSecurityStreamApiApplication.class, args);
    }

}
