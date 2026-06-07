package com.campus.campuspetsys;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.campus.campuspetsys.mapper")
public class CampusPetSysApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusPetSysApplication.class, args);
    }
}