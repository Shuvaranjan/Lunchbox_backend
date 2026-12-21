package com.lunchbox_backend.app;

import lombok.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class LunchboxBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(LunchboxBackendApplication.class, args);
	}
}