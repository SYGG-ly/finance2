package com.intern.finance;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.intern.finance.mapper")
public class FinanceSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanceSystemApplication.class, args);
    }
}
