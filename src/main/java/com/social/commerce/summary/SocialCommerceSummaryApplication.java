package com.social.commerce.summary;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SocialCommerceSummaryApplication {

	public static void main(String[] args) {
		SpringApplication.run(SocialCommerceSummaryApplication.class, args);
	}

}
