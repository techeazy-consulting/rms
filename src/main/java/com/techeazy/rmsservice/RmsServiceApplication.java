package com.techeazy.rmsservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
public class RmsServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(RmsServiceApplication.class, args);
	}

}
