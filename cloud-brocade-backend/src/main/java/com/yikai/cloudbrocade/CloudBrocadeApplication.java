package com.yikai.cloudbrocade;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.yikai.cloudbrocade.mapper")
public class CloudBrocadeApplication {
    public static void main(String[] args) {
        SpringApplication.run(CloudBrocadeApplication.class, args);
    }
}