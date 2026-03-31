package com.cathaybank.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 帳戶查詢 API 應用程式主類別
 * 
 * Spring Boot 應用程式的進入點。
 * 使用 @SpringBootApplication 註解啟用自動配置、元件掃描和配置屬性。
 */
@SpringBootApplication
public class AccountApplication {
    
    /**
     * 應用程式主方法
     * 
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(AccountApplication.class, args);
        
        // 輸出啟動訊息
        System.out.println("=".repeat(60));
        System.out.println("凱基銀行帳戶查詢 API (Java/Spring Boot) 已啟動");
        System.out.println("API 端點：http://localhost:8080");
        System.out.println("測試餘額查詢：curl http://localhost:8080/api/account/ACC001/balance");
        System.out.println("測試交易記錄：curl http://localhost:8080/api/account/ACC001/transactions");
        System.out.println("=".repeat(60));
    }
}

// Made with Bob