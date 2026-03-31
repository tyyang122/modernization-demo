package com.cathaybank.account.controller;

import com.cathaybank.account.model.BalanceResponse;
import com.cathaybank.account.model.ErrorResponse;
import com.cathaybank.account.model.Transaction;
import com.cathaybank.account.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * AccountController 單元測試
 * 
 * 使用 JUnit 5 和 Mockito 測試 AccountController 的所有 REST API 端點。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AccountController 單元測試")
class AccountControllerTest {
    
    @Mock
    private AccountService accountService;
    
    @InjectMocks
    private AccountController accountController;
    
    // ==================== getBalance() 測試 ====================
    
    @Test
    @DisplayName("查詢有效帳號餘額應回傳 200 OK 和正確的餘額資訊")
    void testGetBalance_ValidAccount_Returns200WithBalanceInfo() {
        // Given
        String accountId = "ACC001";
        BigDecimal balance = new BigDecimal("50000.00");
        
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof BalanceResponse);
        
        BalanceResponse balanceResponse = (BalanceResponse) response.getBody();
        assertEquals(accountId, balanceResponse.getAccountId());
        assertEquals(balance, balanceResponse.getBalance());
        assertEquals("TWD", balanceResponse.getCurrency());
        
        verify(accountService, times(1)).getBalance(accountId);
        verify(accountService, times(1)).accountExists(accountId);
    }
    
    @Test
    @DisplayName("查詢無效帳號餘額應回傳 404 Not Found 和錯誤訊息")
    void testGetBalance_InvalidAccount_Returns404WithErrorMessage() {
        // Given
        String accountId = "ACC999";
        
        when(accountService.getBalance(accountId)).thenReturn(BigDecimal.ZERO);
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof ErrorResponse);
        
        ErrorResponse errorResponse = (ErrorResponse) response.getBody();
        assertEquals("帳戶不存在", errorResponse.getError());
        assertEquals(accountId, errorResponse.getAccountId());
        
        verify(accountService, times(1)).getBalance(accountId);
        verify(accountService, times(1)).accountExists(accountId);
    }
    
    @Test
    @DisplayName("查詢餘額為 0 但帳號存在應回傳 200 OK")
    void testGetBalance_ZeroBalanceButAccountExists_Returns200() {
        // Given
        String accountId = "ACC004";
        BigDecimal balance = BigDecimal.ZERO;
        
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof BalanceResponse);
        
        BalanceResponse balanceResponse = (BalanceResponse) response.getBody();
        assertEquals(accountId, balanceResponse.getAccountId());
        assertEquals(BigDecimal.ZERO, balanceResponse.getBalance());
        assertEquals("TWD", balanceResponse.getCurrency());
        
        verify(accountService, times(1)).getBalance(accountId);
        verify(accountService, times(1)).accountExists(accountId);
    }
    
    @Test
    @DisplayName("查詢多個有效帳號應回傳不同的餘額")
    void testGetBalance_MultipleValidAccounts_ReturnsDifferentBalances() {
        // Given
        String accountId1 = "ACC001";
        String accountId2 = "ACC002";
        String accountId3 = "ACC003";
        
        BigDecimal balance1 = new BigDecimal("50000.00");
        BigDecimal balance2 = new BigDecimal("120000.00");
        BigDecimal balance3 = new BigDecimal("8500.50");
        
        when(accountService.getBalance(accountId1)).thenReturn(balance1);
        when(accountService.accountExists(accountId1)).thenReturn(true);
        
        when(accountService.getBalance(accountId2)).thenReturn(balance2);
        when(accountService.accountExists(accountId2)).thenReturn(true);
        
        when(accountService.getBalance(accountId3)).thenReturn(balance3);
        when(accountService.accountExists(accountId3)).thenReturn(true);
        
        // When
        ResponseEntity<?> response1 = accountController.getBalance(accountId1);
        ResponseEntity<?> response2 = accountController.getBalance(accountId2);
        ResponseEntity<?> response3 = accountController.getBalance(accountId3);
        
        // Then
        BalanceResponse balanceResponse1 = (BalanceResponse) response1.getBody();
        BalanceResponse balanceResponse2 = (BalanceResponse) response2.getBody();
        BalanceResponse balanceResponse3 = (BalanceResponse) response3.getBody();
        
        assertEquals(balance1, balanceResponse1.getBalance());
        assertEquals(balance2, balanceResponse2.getBalance());
        assertEquals(balance3, balanceResponse3.getBalance());
    }
    
    // ==================== getTransactions() 測試 ====================
    
    @Test
    @DisplayName("查詢有效帳號交易記錄應回傳 200 OK 和交易列表")
    void testGetTransactions_ValidAccount_Returns200WithTransactionList() {
        // Given
        String accountId = "ACC001";
        List<Transaction> mockTransactions = createMockTransactions();
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(mockTransactions);
        
        // When
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof List);
        
        @SuppressWarnings("unchecked")
        List<Transaction> transactions = (List<Transaction>) response.getBody();
        assertEquals(3, transactions.size());
        
        verify(accountService, times(1)).accountExists(accountId);
        verify(accountService, times(1)).getRecentTransactions(accountId);
    }
    
    @Test
    @DisplayName("查詢無效帳號交易記錄應回傳 404 Not Found 和錯誤訊息")
    void testGetTransactions_InvalidAccount_Returns404WithErrorMessage() {
        // Given
        String accountId = "ACC999";
        
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof ErrorResponse);
        
        ErrorResponse errorResponse = (ErrorResponse) response.getBody();
        assertEquals("帳戶不存在", errorResponse.getError());
        assertEquals(accountId, errorResponse.getAccountId());
        
        verify(accountService, times(1)).accountExists(accountId);
        verify(accountService, never()).getRecentTransactions(accountId);
    }
    
    @Test
    @DisplayName("查詢交易記錄應回傳正確的交易資訊")
    void testGetTransactions_ValidAccount_ReturnsCorrectTransactionDetails() {
        // Given
        String accountId = "ACC001";
        List<Transaction> mockTransactions = createMockTransactions();
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(mockTransactions);
        
        // When
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then
        @SuppressWarnings("unchecked")
        List<Transaction> transactions = (List<Transaction>) response.getBody();
        
        // 驗證第一筆交易
        Transaction firstTransaction = transactions.get(0);
        assertEquals(new BigDecimal("-500"), firstTransaction.getAmount());
        assertEquals("ATM 提款", firstTransaction.getDescription());
        assertEquals(new BigDecimal("50000.00"), firstTransaction.getBalance());
        
        // 驗證第二筆交易
        Transaction secondTransaction = transactions.get(1);
        assertEquals(new BigDecimal("3000"), secondTransaction.getAmount());
        assertEquals("薪資入帳", secondTransaction.getDescription());
        
        // 驗證第三筆交易
        Transaction thirdTransaction = transactions.get(2);
        assertEquals(new BigDecimal("-1200"), thirdTransaction.getAmount());
        assertEquals("信用卡繳費", thirdTransaction.getDescription());
    }
    
    @Test
    @DisplayName("查詢空交易記錄應回傳 200 OK 和空列表")
    void testGetTransactions_ValidAccountWithNoTransactions_Returns200WithEmptyList() {
        // Given
        String accountId = "ACC001";
        List<Transaction> emptyTransactions = new ArrayList<>();
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(emptyTransactions);
        
        // When
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        @SuppressWarnings("unchecked")
        List<Transaction> transactions = (List<Transaction>) response.getBody();
        assertTrue(transactions.isEmpty());
        
        verify(accountService, times(1)).accountExists(accountId);
        verify(accountService, times(1)).getRecentTransactions(accountId);
    }
    
    // ==================== 整合測試 ====================
    
    @Test
    @DisplayName("整合測試：查詢餘額和交易記錄應使用相同的帳號驗證邏輯")
    void testIntegration_BalanceAndTransactions_UseSameAccountValidation() {
        // Given
        String validAccountId = "ACC001";
        String invalidAccountId = "ACC999";
        
        BigDecimal balance = new BigDecimal("50000.00");
        List<Transaction> transactions = createMockTransactions();
        
        // 設定有效帳號的 mock
        when(accountService.getBalance(validAccountId)).thenReturn(balance);
        when(accountService.accountExists(validAccountId)).thenReturn(true);
        when(accountService.getRecentTransactions(validAccountId)).thenReturn(transactions);
        
        // 設定無效帳號的 mock
        when(accountService.getBalance(invalidAccountId)).thenReturn(BigDecimal.ZERO);
        when(accountService.accountExists(invalidAccountId)).thenReturn(false);
        
        // When & Then - 有效帳號
        ResponseEntity<?> balanceResponse = accountController.getBalance(validAccountId);
        ResponseEntity<?> transactionsResponse = accountController.getTransactions(validAccountId);
        
        assertEquals(HttpStatus.OK, balanceResponse.getStatusCode());
        assertEquals(HttpStatus.OK, transactionsResponse.getStatusCode());
        
        // When & Then - 無效帳號
        ResponseEntity<?> invalidBalanceResponse = accountController.getBalance(invalidAccountId);
        ResponseEntity<?> invalidTransactionsResponse = accountController.getTransactions(invalidAccountId);
        
        assertEquals(HttpStatus.NOT_FOUND, invalidBalanceResponse.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, invalidTransactionsResponse.getStatusCode());
    }
    
    @Test
    @DisplayName("整合測試：錯誤回應格式應一致")
    void testIntegration_ErrorResponseFormat_ShouldBeConsistent() {
        // Given
        String accountId = "ACC999";
        
        when(accountService.getBalance(accountId)).thenReturn(BigDecimal.ZERO);
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When
        ResponseEntity<?> balanceResponse = accountController.getBalance(accountId);
        ResponseEntity<?> transactionsResponse = accountController.getTransactions(accountId);
        
        // Then
        ErrorResponse balanceError = (ErrorResponse) balanceResponse.getBody();
        ErrorResponse transactionsError = (ErrorResponse) transactionsResponse.getBody();
        
        assertEquals(balanceError.getError(), transactionsError.getError());
        assertEquals(balanceError.getAccountId(), transactionsError.getAccountId());
    }
    
    // ==================== 輔助方法 ====================
    
    /**
     * 建立模擬的交易記錄列表
     */
    private List<Transaction> createMockTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        
        // 第一筆交易：ATM 提款
        Transaction transaction1 = new Transaction();
        transaction1.setDate(LocalDateTime.now().minusDays(1));
        transaction1.setAmount(new BigDecimal("-500"));
        transaction1.setDescription("ATM 提款");
        transaction1.setBalance(new BigDecimal("50000.00"));
        transactions.add(transaction1);
        
        // 第二筆交易：薪資入帳
        Transaction transaction2 = new Transaction();
        transaction2.setDate(LocalDateTime.now().minusDays(2));
        transaction2.setAmount(new BigDecimal("3000"));
        transaction2.setDescription("薪資入帳");
        transaction2.setBalance(new BigDecimal("50500.00"));
        transactions.add(transaction2);
        
        // 第三筆交易：信用卡繳費
        Transaction transaction3 = new Transaction();
        transaction3.setDate(LocalDateTime.now().minusDays(5));
        transaction3.setAmount(new BigDecimal("-1200"));
        transaction3.setDescription("信用卡繳費");
        transaction3.setBalance(new BigDecimal("47500.00"));
        transactions.add(transaction3);
        
        return transactions;
    }
}

// Made with Bob