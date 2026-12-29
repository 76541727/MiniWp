package com.miniwp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.miniwp.mapper")
public class MiniWpApplication {

    public static void main(String[] args) {
        SpringApplication.run(MiniWpApplication.class, args);
    }
}
