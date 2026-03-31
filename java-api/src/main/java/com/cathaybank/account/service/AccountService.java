package com.cathaybank.account.service;

import com.cathaybank.account.model.Transaction;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 帳戶服務類別
 * 
 * 提供帳戶相關的業務邏輯，包括餘額查詢、帳戶驗證和交易記錄查詢。
 * 使用記憶體內的 Map 模擬資料庫儲存。
 */
@Service
public class AccountService {
    
    /**
     * 模擬銀行的帳戶資料
     * 使用靜態 Map 儲存帳號和對應的餘額
     */
    private static final Map<String, BigDecimal> accounts = new HashMap<>();
    
    // 靜態初始化區塊：設定測試資料
    static {
        accounts.put("ACC001", new BigDecimal("50000.00"));   // 張先生的帳戶
        accounts.put("ACC002", new BigDecimal("120000.00"));  // 李小姐的帳戶
        accounts.put("ACC003", new BigDecimal("8500.50"));    // 王先生的帳戶
    }
    
    /**
     * 查詢帳戶餘額
     * 
     * @param accountId 帳號 ID
     * @return 帳戶餘額，若帳號不存在則回傳 0
     */
    public BigDecimal getBalance(String accountId) {
        return accounts.getOrDefault(accountId, BigDecimal.ZERO);
    }
    
    /**
     * 檢查帳號是否存在
     * 
     * @param accountId 帳號 ID
     * @return 若帳號存在回傳 true，否則回傳 false
     */
    public boolean accountExists(String accountId) {
        return accounts.containsKey(accountId);
    }
    
    /**
     * 查詢帳戶的近期交易記錄
     * 
     * 回傳模擬的交易記錄（從最新到最舊），包含 3 筆交易。
     * 交易記錄包括日期、金額、描述和交易後餘額。
     * 
     * @param accountId 帳號 ID
     * @return 交易記錄列表
     */
    public List<Transaction> getRecentTransactions(String accountId) {
        // 取得當前餘額
        BigDecimal currentBalance = getBalance(accountId);
        
        // 建立交易記錄列表
        List<Transaction> transactions = new ArrayList<>();
        
        // 第一筆交易：ATM 提款（最新）
        transactions.add(new Transaction(
            LocalDateTime.now().minusDays(1),
            new BigDecimal("-500"),
            "ATM 提款",
            currentBalance  // 交易後餘額：50000
        ));
        
        // 第二筆交易：薪資入帳
        transactions.add(new Transaction(
            LocalDateTime.now().minusDays(2),
            new BigDecimal("3000"),
            "薪資入帳",
            currentBalance.add(new BigDecimal("500"))  // 交易後餘額：50500
        ));
        
        // 第三筆交易：信用卡繳費（最舊）
        transactions.add(new Transaction(
            LocalDateTime.now().minusDays(5),
            new BigDecimal("-1200"),
            "信用卡繳費",
            currentBalance.add(new BigDecimal("500")).subtract(new BigDecimal("3000"))  // 交易後餘額：47500
        ));
        
        return transactions;
    }
}

// Made with Bob