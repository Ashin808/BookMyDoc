package com.BookMyDoc.BookMyDoc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BookMyDocApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookMyDocApplication.class, args);
    }
    
}