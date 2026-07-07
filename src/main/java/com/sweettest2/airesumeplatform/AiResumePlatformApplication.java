package com.sweettest2.airesumeplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class AiResumePlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiResumePlatformApplication.class, args);
    }

}
