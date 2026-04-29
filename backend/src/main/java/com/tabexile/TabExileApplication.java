package com.tabexile;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TabExileApplication {
    public static void main(String[] args) {
        SpringApplication.run(TabExileApplication.class, args);
    }
}
