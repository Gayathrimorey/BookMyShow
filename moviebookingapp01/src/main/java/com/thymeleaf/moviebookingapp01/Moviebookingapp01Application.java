package com.thymeleaf.moviebookingapp01;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import lombok.extern.slf4j.Slf4j;
@Slf4j
@SpringBootApplication
public class Moviebookingapp01Application {

	public static void main(String[] args) {
		SpringApplication.run(Moviebookingapp01Application.class, args);
		log.info("Movie Booking has open!!");
		
	}

}
