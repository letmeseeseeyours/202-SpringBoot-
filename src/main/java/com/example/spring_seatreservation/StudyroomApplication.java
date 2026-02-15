package com.example.spring_seatreservation;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ComponentScan(basePackages = {"com.example.spring_seatreservation", "com.example.studyroom"})
@MapperScan("com.example.studyroom.mapper")
@EnableScheduling
public class StudyroomApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudyroomApplication.class, args);
    }
}