package com.smartqa;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.smartqa.mapper")
public class SmartQaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartQaApplication.class, args);
    }
}
