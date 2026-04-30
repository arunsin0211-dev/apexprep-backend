package com.anynomit.apexprepai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ApexprepaiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApexprepaiApplication.class, args);
	}

}
