package com.changeimpact;

import com.changeimpact.config.ChangeImpactProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ChangeImpactProperties.class)
public class ChangeImpactApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChangeImpactApplication.class, args);
    }
}
