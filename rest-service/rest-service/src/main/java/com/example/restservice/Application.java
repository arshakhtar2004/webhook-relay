package com.example.restservice;

import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class Application {

    @Bean
    public RestClient restClient() {
        return RestClient.builder().baseUrl("http://localhost:8080").build();
    }
    
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}

