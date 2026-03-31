package com.cathaybank.account.service;

import com.cathaybank.account.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AccountService 單元測試
 * 
 * 使用 JUnit 5 測試 AccountService 的所有業務邏輯方法。
 */
@DisplayName("AccountService 單元測試")
class AccountServiceTest {
    
    private AccountService accountService;
    
    @BeforeEach
    void setUp() {
        accountService = new AccountService();
    }
    
    // ==================== getBalance() 測試 ====================
    
    @Test
    @DisplayName("查詢有效帳號 ACC001 應回傳正確餘額 50000.00")
    void testGetBalance_ValidAccount_ACC001_ReturnsCorrectBalance() {
        // Given
        String accountId = "ACC001";
        BigDecimal expectedBalance = new BigDecimal("50000.00");
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertEquals(expectedBalance, actualBalance);
    }
    
    @Test
    @DisplayName("查詢有效帳號 ACC002 應回傳正確餘額 120000.00")
    void testGetBalance_ValidAccount_ACC002_ReturnsCorrectBalance() {
        // Given
        String accountId = "ACC002";
        BigDecimal expectedBalance = new BigDecimal("120000.00");
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertEquals(expectedBalance, actualBalance);
    }
    
    @Test
    @DisplayName("查詢有效帳號 ACC003 應回傳正確餘額 8500.50")
    void testGetBalance_ValidAccount_ACC003_ReturnsCorrectBalance() {
        // Given
        String accountId = "ACC003";
        BigDecimal expectedBalance = new BigDecimal("8500.50");
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertEquals(expectedBalance, actualBalance);
    }
    
    @Test
    @DisplayName("查詢無效帳號應回傳 0")
    void testGetBalance_InvalidAccount_ReturnsZero() {
        // Given
        String accountId = "ACC999";
        BigDecimal expectedBalance = BigDecimal.ZERO;
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertEquals(expectedBalance, actualBalance);
    }
    
    @Test
    @DisplayName("查詢空字串帳號應回傳 0")
    void testGetBalance_EmptyAccountId_ReturnsZero() {
        // Given
        String accountId = "";
        BigDecimal expectedBalance = BigDecimal.ZERO;
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertEquals(expectedBalance, actualBalance);
    }
    
    @Test
    @DisplayName("查詢 null 帳號應回傳 0")
    void testGetBalance_NullAccountId_ReturnsZero() {
        // Given
        String accountId = null;
        BigDecimal expectedBalance = BigDecimal.ZERO;
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertEquals(expectedBalance, actualBalance);
    }
    
    // ==================== accountExists() 測試 ====================
    
    @Test
    @DisplayName("檢查有效帳號 ACC001 應回傳 true")
    void testAccountExists_ValidAccount_ACC001_ReturnsTrue() {
        // Given
        String accountId = "ACC001";
        
        // When
        boolean exists = accountService.accountExists(accountId);
        
        // Then
        assertTrue(exists);
    }
    
    @Test
    @DisplayName("檢查有效帳號 ACC002 應回傳 true")
    void testAccountExists_ValidAccount_ACC002_ReturnsTrue() {
        // Given
        String accountId = "ACC002";
        
        // When
        boolean exists = accountService.accountExists(accountId);
        
        // Then
        assertTrue(exists);
    }
    
    @Test
    @DisplayName("檢查有效帳號 ACC003 應回傳 true")
    void testAccountExists_ValidAccount_ACC003_ReturnsTrue() {
        // Given
        String accountId = "ACC003";
        
        // When
        boolean exists = accountService.accountExists(accountId);
        
        // Then
        assertTrue(exists);
    }
    
    @Test
    @DisplayName("檢查無效帳號應回傳 false")
    void testAccountExists_InvalidAccount_ReturnsFalse() {
        // Given
        String accountId = "ACC999";
        
        // When
        boolean exists = accountService.accountExists(accountId);
        
        // Then
        assertFalse(exists);
    }
    
    @Test
    @DisplayName("檢查空字串帳號應回傳 false")
    void testAccountExists_EmptyAccountId_ReturnsFalse() {
        // Given
        String accountId = "";
        
        // When
        boolean exists = accountService.accountExists(accountId);
        
        // Then
        assertFalse(exists);
    }
    
    @Test
    @DisplayName("檢查 null 帳號應回傳 false")
    void testAccountExists_NullAccountId_ReturnsFalse() {
        // Given
        String accountId = null;
        
        // When
        boolean exists = accountService.accountExists(accountId);
        
        // Then
        assertFalse(exists);
    }
    
    // ==================== getRecentTransactions() 測試 ====================
    
    @Test
    @DisplayName("查詢有效帳號的交易記錄應回傳 3 筆交易")
    void testGetRecentTransactions_ValidAccount_ReturnsThreeTransactions() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Then
        assertNotNull(transactions);
        assertEquals(3, transactions.size());
    }
    
    @Test
    @DisplayName("查詢交易記錄應包含正確的交易資訊")
    void testGetRecentTransactions_ValidAccount_ReturnsCorrectTransactionDetails() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Then
        // 第一筆交易：ATM 提款
        Transaction firstTransaction = transactions.get(0);
        assertNotNull(firstTransaction.getDate());
        assertEquals(new BigDecimal("-500"), firstTransaction.getAmount());
        assertEquals("ATM 提款", firstTransaction.getDescription());
        assertEquals(new BigDecimal("50000.00"), firstTransaction.getBalance());
        
        // 第二筆交易：薪資入帳
        Transaction secondTransaction = transactions.get(1);
        assertNotNull(secondTransaction.getDate());
        assertEquals(new BigDecimal("3000"), secondTransaction.getAmount());
        assertEquals("薪資入帳", secondTransaction.getDescription());
        assertEquals(new BigDecimal("50500.00"), secondTransaction.getBalance());
        
        // 第三筆交易：信用卡繳費
        Transaction thirdTransaction = transactions.get(2);
        assertNotNull(thirdTransaction.getDate());
        assertEquals(new BigDecimal("-1200"), thirdTransaction.getAmount());
        assertEquals("信用卡繳費", thirdTransaction.getDescription());
        assertEquals(new BigDecimal("47500.00"), thirdTransaction.getBalance());
    }
    
    @Test
    @DisplayName("查詢交易記錄應按日期降序排列（最新在前）")
    void testGetRecentTransactions_ValidAccount_TransactionsInDescendingOrder() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Then
        assertTrue(transactions.get(0).getDate().isAfter(transactions.get(1).getDate()));
        assertTrue(transactions.get(1).getDate().isAfter(transactions.get(2).getDate()));
    }
    
    @Test
    @DisplayName("查詢不同帳號的交易記錄應回傳相同數量")
    void testGetRecentTransactions_DifferentAccounts_ReturnsSameCount() {
        // Given
        String accountId1 = "ACC001";
        String accountId2 = "ACC002";
        String accountId3 = "ACC003";
        
        // When
        List<Transaction> transactions1 = accountService.getRecentTransactions(accountId1);
        List<Transaction> transactions2 = accountService.getRecentTransactions(accountId2);
        List<Transaction> transactions3 = accountService.getRecentTransactions(accountId3);
        
        // Then
        assertEquals(3, transactions1.size());
        assertEquals(3, transactions2.size());
        assertEquals(3, transactions3.size());
    }
    
    @Test
    @DisplayName("查詢無效帳號的交易記錄應回傳 3 筆交易（餘額為 0）")
    void testGetRecentTransactions_InvalidAccount_ReturnsThreeTransactionsWithZeroBalance() {
        // Given
        String accountId = "ACC999";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Then
        assertNotNull(transactions);
        assertEquals(3, transactions.size());
        assertEquals(BigDecimal.ZERO, transactions.get(0).getBalance());
    }
    
    // ==================== 整合測試 ====================
    
    @Test
    @DisplayName("整合測試：查詢餘額和驗證帳號存在應一致")
    void testIntegration_BalanceAndExistence_ShouldBeConsistent() {
        // Given
        String validAccountId = "ACC001";
        String invalidAccountId = "ACC999";
        
        // When & Then - 有效帳號
        assertTrue(accountService.accountExists(validAccountId));
        assertNotEquals(BigDecimal.ZERO, accountService.getBalance(validAccountId));
        
        // When & Then - 無效帳號
        assertFalse(accountService.accountExists(invalidAccountId));
        assertEquals(BigDecimal.ZERO, accountService.getBalance(invalidAccountId));
    }
    
    @Test
    @DisplayName("整合測試：交易記錄的餘額應與帳戶餘額一致")
    void testIntegration_TransactionBalanceMatchesAccountBalance() {
        // Given
        String accountId = "ACC001";
        
        // When
        BigDecimal accountBalance = accountService.getBalance(accountId);
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        BigDecimal firstTransactionBalance = transactions.get(0).getBalance();
        
        // Then
        assertEquals(accountBalance, firstTransactionBalance);
    }
}

// Made with Bob