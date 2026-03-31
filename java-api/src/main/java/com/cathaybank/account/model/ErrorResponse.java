package com.cathaybank.account.model;

/**
 * 錯誤回應資料模型
 * 
 * 用於回傳 API 錯誤訊息，包含錯誤描述和相關的帳號 ID。
 */
public class ErrorResponse {
    
    /**
     * 錯誤訊息
     */
    private String error;
    
    /**
     * 相關的帳號 ID
     */
    private String accountId;
    
    /**
     * 預設建構子
     */
    public ErrorResponse() {
    }
    
    /**
     * 完整建構子
     * 
     * @param error 錯誤訊息
     * @param accountId 相關的帳號 ID
     */
    public ErrorResponse(String error, String accountId) {
        this.error = error;
        this.accountId = accountId;
    }
    
    // Getters and Setters
    
    public String getError() {
        return error;
    }
    
    public void setError(String error) {
        this.error = error;
    }
    
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
}

// Made with Bob