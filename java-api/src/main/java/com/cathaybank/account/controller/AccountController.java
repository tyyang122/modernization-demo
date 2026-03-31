package com.cathaybank.account.controller;

import com.cathaybank.account.model.BalanceResponse;
import com.cathaybank.account.model.ErrorResponse;
import com.cathaybank.account.model.Transaction;
import com.cathaybank.account.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * 帳戶控制器
 * 
 * 提供帳戶相關的 REST API 端點，包括餘額查詢和交易記錄查詢。
 * 所有端點都以 /api/account 為基礎路徑。
 */
@RestController
@RequestMapping("/api/account")
public class AccountController {
    
    private final AccountService accountService;
    
    /**
     * 建構子注入
     * 
     * @param accountService 帳戶服務實例
     */
    @Autowired
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }
    
    /**
     * 查詢帳戶餘額
     * 
     * 端點：GET /api/account/{accountId}/balance
     * 
     * @param accountId 帳號 ID
     * @return 若帳號存在，回傳 200 OK 和餘額資訊；若帳號不存在，回傳 404 Not Found 和錯誤訊息
     */
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<?> getBalance(@PathVariable String accountId) {
        // 查詢餘額
        BigDecimal balance = accountService.getBalance(accountId);
        
        // 檢查帳號是否存在
        if (balance.compareTo(BigDecimal.ZERO) == 0 && !accountService.accountExists(accountId)) {
            // 帳號不存在，回傳 404 錯誤
            ErrorResponse errorResponse = new ErrorResponse("帳戶不存在", accountId);
            return ResponseEntity.status(404).body(errorResponse);
        }
        
        // 帳號存在，回傳餘額資訊
        BalanceResponse response = new BalanceResponse(accountId, balance, "TWD");
        return ResponseEntity.ok(response);
    }
    
    /**
     * 查詢帳戶交易記錄
     * 
     * 端點：GET /api/account/{accountId}/transactions
     * 
     * @param accountId 帳號 ID
     * @return 若帳號存在，回傳 200 OK 和交易記錄列表；若帳號不存在，回傳 404 Not Found 和錯誤訊息
     */
    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<?> getTransactions(@PathVariable String accountId) {
        // 檢查帳號是否存在
        if (!accountService.accountExists(accountId)) {
            // 帳號不存在，回傳 404 錯誤
            ErrorResponse errorResponse = new ErrorResponse("帳戶不存在", accountId);
            return ResponseEntity.status(404).body(errorResponse);
        }
        
        // 帳號存在，查詢並回傳交易記錄
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        return ResponseEntity.ok(transactions);
    }
}

// Made with Bob