package org.example.genericapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication(scanBasePackages = "org.example.genericapi")
public class GenericApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(GenericApiApplication.class, args);
    }

}