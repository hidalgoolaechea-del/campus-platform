package com.campus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CampusApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusApplication.class, args);
        System.out.println("===================================");
        System.out.println("  校园智友平台启动成功！");
        System.out.println("  后端地址: http://127.0.0.1:8123");
        System.out.println("===================================");
    }
}
