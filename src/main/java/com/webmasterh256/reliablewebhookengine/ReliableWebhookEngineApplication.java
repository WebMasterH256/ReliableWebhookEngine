package com.webmasterh256.reliablewebhookengine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ReliableWebhookEngineApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReliableWebhookEngineApplication.class, args);
    System.out.println("Application started with success!");
	}

}
