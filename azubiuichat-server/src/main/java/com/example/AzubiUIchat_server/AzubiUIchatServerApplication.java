package com.example.AzubiUIchat_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AzubiUIchatServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(AzubiUIchatServerApplication.class, args);
	}

}
