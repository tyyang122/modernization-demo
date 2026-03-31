package com.cathaybank.account.model;

import java.math.BigDecimal;

/**
 * 帳戶餘額查詢回應資料模型
 * 
 * 用於回傳帳戶餘額查詢的結果，包含帳號、餘額和幣別。
 */
public class BalanceResponse {
    
    /**
     * 帳號 ID
     */
    private String accountId;
    
    /**
     * 帳戶餘額
     */
    private BigDecimal balance;
    
    /**
     * 幣別（固定為 TWD）
     */
    private String currency;
    
    /**
     * 預設建構子
     */
    public BalanceResponse() {
    }
    
    /**
     * 完整建構子
     * 
     * @param accountId 帳號 ID
     * @param balance 帳戶餘額
     * @param currency 幣別
     */
    public BalanceResponse(String accountId, BigDecimal balance, String currency) {
        this.accountId = accountId;
        this.balance = balance;
        this.currency = currency;
    }
    
    // Getters and Setters
    
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
    
    public BigDecimal getBalance() {
        return balance;
    }
    
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
}

// Made with Bob