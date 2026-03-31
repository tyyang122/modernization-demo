package com.cathaybank.account.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * AccountController 整合測試
 * 
 * 使用 MockMvc 測試完整的 HTTP 請求/回應流程，包括 JSON 序列化/反序列化。
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("AccountController 整合測試")
class AccountControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    // ==================== getBalance() 整合測試 ====================
    
    @Test
    @DisplayName("GET /api/account/ACC001/balance 應回傳 200 和正確的 JSON 格式")
    void testGetBalance_ACC001_Returns200WithCorrectJson() throws Exception {
        mockMvc.perform(get("/api/account/ACC001/balance"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accountId").value("ACC001"))
                .andExpect(jsonPath("$.balance").value(50000.00))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }
    
    @Test
    @DisplayName("GET /api/account/ACC002/balance 應回傳 200 和正確的餘額")
    void testGetBalance_ACC002_Returns200WithCorrectBalance() throws Exception {
        mockMvc.perform(get("/api/account/ACC002/balance"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accountId").value("ACC002"))
                .andExpect(jsonPath("$.balance").value(120000.00))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }
    
    @Test
    @DisplayName("GET /api/account/ACC003/balance 應回傳 200 和正確的小數餘額")
    void testGetBalance_ACC003_Returns200WithDecimalBalance() throws Exception {
        mockMvc.perform(get("/api/account/ACC003/balance"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accountId").value("ACC003"))
                .andExpect(jsonPath("$.balance").value(8500.50))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }
    
    @Test
    @DisplayName("GET /api/account/ACC999/balance 應回傳 404 和錯誤訊息")
    void testGetBalance_InvalidAccount_Returns404WithError() throws Exception {
        mockMvc.perform(get("/api/account/ACC999/balance"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("帳戶不存在"))
                .andExpect(jsonPath("$.accountId").value("ACC999"));
    }
    
    @Test
    @DisplayName("GET /api/account/INVALID/balance 應回傳 404")
    void testGetBalance_AnyInvalidAccount_Returns404() throws Exception {
        mockMvc.perform(get("/api/account/INVALID/balance"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("帳戶不存在"))
                .andExpect(jsonPath("$.accountId").value("INVALID"));
    }
    
    // ==================== getTransactions() 整合測試 ====================
    
    @Test
    @DisplayName("GET /api/account/ACC001/transactions 應回傳 200 和 3 筆交易")
    void testGetTransactions_ACC001_Returns200WithThreeTransactions() throws Exception {
        mockMvc.perform(get("/api/account/ACC001/transactions"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(3)));
    }
    
    @Test
    @DisplayName("GET /api/account/ACC001/transactions 應回傳正確的交易資訊")
    void testGetTransactions_ACC001_ReturnsCorrectTransactionDetails() throws Exception {
        mockMvc.perform(get("/api/account/ACC001/transactions"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                // 第一筆交易：ATM 提款
                .andExpect(jsonPath("$[0].amount").value(-500))
                .andExpect(jsonPath("$[0].description").value("ATM 提款"))
                .andExpect(jsonPath("$[0].balance").value(50000.00))
                .andExpect(jsonPath("$[0].date").exists())
                // 第二筆交易：薪資入帳
                .andExpect(jsonPath("$[1].amount").value(3000))
                .andExpect(jsonPath("$[1].description").value("薪資入帳"))
                .andExpect(jsonPath("$[1].balance").value(50500.00))
                .andExpect(jsonPath("$[1].date").exists())
                // 第三筆交易：信用卡繳費
                .andExpect(jsonPath("$[2].amount").value(-1200))
                .andExpect(jsonPath("$[2].description").value("信用卡繳費"))
                .andExpect(jsonPath("$[2].balance").value(47500.00))
                .andExpect(jsonPath("$[2].date").exists());
    }
    
    @Test
    @DisplayName("GET /api/account/ACC002/transactions 應回傳 200 和 3 筆交易")
    void testGetTransactions_ACC002_Returns200WithThreeTransactions() throws Exception {
        mockMvc.perform(get("/api/account/ACC002/transactions"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(3)));
    }
    
    @Test
    @DisplayName("GET /api/account/ACC003/transactions 應回傳 200 和 3 筆交易")
    void testGetTransactions_ACC003_Returns200WithThreeTransactions() throws Exception {
        mockMvc.perform(get("/api/account/ACC003/transactions"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(3)));
    }
    
    @Test
    @DisplayName("GET /api/account/ACC999/transactions 應回傳 404 和錯誤訊息")
    void testGetTransactions_InvalidAccount_Returns404WithError() throws Exception {
        mockMvc.perform(get("/api/account/ACC999/transactions"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("帳戶不存在"))
                .andExpect(jsonPath("$.accountId").value("ACC999"));
    }
    
    @Test
    @DisplayName("GET /api/account/INVALID/transactions 應回傳 404")
    void testGetTransactions_AnyInvalidAccount_Returns404() throws Exception {
        mockMvc.perform(get("/api/account/INVALID/transactions"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("帳戶不存在"))
                .andExpect(jsonPath("$.accountId").value("INVALID"));
    }
    
    // ==================== JSON 格式驗證測試 ====================
    
    @Test
    @DisplayName("餘額查詢回應應包含所有必要欄位")
    void testGetBalance_ResponseContainsAllRequiredFields() throws Exception {
        mockMvc.perform(get("/api/account/ACC001/balance"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").exists())
                .andExpect(jsonPath("$.balance").exists())
                .andExpect(jsonPath("$.currency").exists())
                .andExpect(jsonPath("$.*", hasSize(3))); // 確保只有 3 個欄位
    }
    
    @Test
    @DisplayName("交易記錄回應應包含所有必要欄位")
    void testGetTransactions_ResponseContainsAllRequiredFields() throws Exception {
        mockMvc.perform(get("/api/account/ACC001/transactions"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].date").exists())
                .andExpect(jsonPath("$[0].amount").exists())
                .andExpect(jsonPath("$[0].description").exists())
                .andExpect(jsonPath("$[0].balance").exists())
                .andExpect(jsonPath("$[0].*", hasSize(4))); // 確保每筆交易只有 4 個欄位
    }
    
    @Test
    @DisplayName("錯誤回應應包含所有必要欄位")
    void testError_ResponseContainsAllRequiredFields() throws Exception {
        mockMvc.perform(get("/api/account/ACC999/balance"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.accountId").exists())
                .andExpect(jsonPath("$.*", hasSize(2))); // 確保只有 2 個欄位
    }
    
    // ==================== 日期格式驗證測試 ====================
    
    @Test
    @DisplayName("交易日期應符合 ISO 8601 格式")
    void testGetTransactions_DateFormatIsISO8601() throws Exception {
        mockMvc.perform(get("/api/account/ACC001/transactions"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].date").value(matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}")));
    }
    
    // ==================== 數值精度驗證測試 ====================
    
    @Test
    @DisplayName("餘額應保持小數點後兩位精度")
    void testGetBalance_BalancePrecisionIsTwoDecimalPlaces() throws Exception {
        mockMvc.perform(get("/api/account/ACC003/balance"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(8500.50));
    }
    
    @Test
    @DisplayName("交易金額應保持正確的正負號")
    void testGetTransactions_AmountSignIsCorrect() throws Exception {
        mockMvc.perform(get("/api/account/ACC001/transactions"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amount").value(lessThan(0)))  // ATM 提款（負數）
                .andExpect(jsonPath("$[1].amount").value(greaterThan(0)))  // 薪資入帳（正數）
                .andExpect(jsonPath("$[2].amount").value(lessThan(0)));  // 信用卡繳費（負數）
    }
    
    // ==================== 端點路徑驗證測試 ====================
    
    @Test
    @DisplayName("不存在的端點應回傳 404")
    void testInvalidEndpoint_Returns404() throws Exception {
        mockMvc.perform(get("/api/account/ACC001/invalid"))
                .andDo(print())
                .andExpect(status().isNotFound());
    }
    
    @Test
    @DisplayName("缺少帳號參數的端點應回傳 404")
    void testMissingAccountIdParameter_Returns404() throws Exception {
        mockMvc.perform(get("/api/account//balance"))
                .andDo(print())
                .andExpect(status().isNotFound());
    }
    
    // ==================== CORS 驗證測試 ====================
    
    @Test
    @DisplayName("API 應支援 CORS 請求")
    void testCorsSupport() throws Exception {
        mockMvc.perform(get("/api/account/ACC001/balance")
                        .header("Origin", "http://localhost:3000"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(header().exists("Access-Control-Allow-Origin"));
    }
    
    // ==================== 整合測試 ====================
    
    @Test
    @DisplayName("整合測試：查詢餘額和交易記錄應使用相同的帳號資料")
    void testIntegration_BalanceAndTransactions_UseSameAccountData() throws Exception {
        // 查詢餘額
        String balanceResponse = mockMvc.perform(get("/api/account/ACC001/balance"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        
        // 查詢交易記錄
        String transactionsResponse = mockMvc.perform(get("/api/account/ACC001/transactions"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        
        // 驗證兩個回應都包含相同的帳號資訊
        assert balanceResponse.contains("ACC001");
        assert transactionsResponse.contains("50000.00");
    }
    
    @Test
    @DisplayName("整合測試：所有有效帳號都應該可以查詢餘額和交易記錄")
    void testIntegration_AllValidAccounts_CanQueryBalanceAndTransactions() throws Exception {
        String[] validAccounts = {"ACC001", "ACC002", "ACC003"};
        
        for (String accountId : validAccounts) {
            // 查詢餘額
            mockMvc.perform(get("/api/account/" + accountId + "/balance"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.accountId").value(accountId));
            
            // 查詢交易記錄
            mockMvc.perform(get("/api/account/" + accountId + "/transactions"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(3)));
        }
    }
    
    @Test
    @DisplayName("整合測試：所有無效帳號都應該回傳一致的錯誤格式")
    void testIntegration_AllInvalidAccounts_ReturnConsistentErrorFormat() throws Exception {
        String[] invalidAccounts = {"ACC999", "INVALID", "TEST123"};
        
        for (String accountId : invalidAccounts) {
            // 查詢餘額
            mockMvc.perform(get("/api/account/" + accountId + "/balance"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("帳戶不存在"))
                    .andExpect(jsonPath("$.accountId").value(accountId));
            
            // 查詢交易記錄
            mockMvc.perform(get("/api/account/" + accountId + "/transactions"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("帳戶不存在"))
                    .andExpect(jsonPath("$.accountId").value(accountId));
        }
    }
}

// Made with Bob