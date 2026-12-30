package com.sipkart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SipkartApplication {

    public static void main(String[] args) {
        SpringApplication.run(SipkartApplication.class, args);
    }
}
