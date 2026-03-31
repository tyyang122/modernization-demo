# .NET Core 到 Java/Spring Boot 遷移設計文件

## 專案資訊

- **專案名稱**: 凱基銀行帳戶查詢 API 現代化遷移
- **Issue**: [#1 將專案從.netcore 轉換為java 程式碼](https://github.com/tyyang122/modernization-demo/issues/1)
- **建立日期**: 2026-03-31
- **目標框架**: Java 17 + Spring Boot 3.x
- **原始框架**: .NET Core 6.0

---

## 執行摘要

本專案旨在將現有的 .NET Core 6.0 帳戶查詢 API 遷移至 Java/Spring Boot 平台，確保功能完整性、API 相容性和業務邏輯一致性。遷移將採用現代化的 Java 開發實踐，包括 Spring Boot 3.x、RESTful 設計模式和依賴注入。

---

## 目錄

1. [專案概述](#專案概述)
2. [現況分析](#現況分析)
3. [技術架構設計](#技術架構設計)
4. [遷移策略](#遷移策略)
5. [驗收標準](#驗收標準)
6. [實作計畫](#實作計畫)
7. [風險評估與緩解](#風險評估與緩解)
8. [測試策略](#測試策略)
9. [附錄](#附錄)

---

## 專案概述

### 業務背景

凱基銀行帳戶查詢 API 提供兩個核心功能：
1. **帳戶餘額查詢** - 即時查詢指定帳戶的當前餘額
2. **交易記錄查詢** - 查詢指定帳戶的近期交易明細

### 遷移目標

- ✅ 將 .NET Core 6.0 API 完整遷移至 Java/Spring Boot
- ✅ 保持 100% API 相容性（端點、請求、回應格式）
- ✅ 維持相同的業務邏輯和資料結構
- ✅ 採用 Spring Boot 最佳實踐
- ✅ 確保程式碼可維護性和可擴展性

---

## 現況分析

### 原始專案結構

```
dotnet-api/
├── Program.cs              # 應用程式進入點、服務配置
├── AccountController.cs    # API 端點定義（2個端點）
├── AccountService.cs       # 業務邏輯實作
└── Account.API.csproj      # 專案配置檔
```

### 核心功能分析

#### 1. 帳戶餘額查詢

**端點**: `GET /api/account/{accountId}/balance`

**業務邏輯**:
- 接收帳號 ID 作為路徑參數
- 從記憶體資料結構查詢餘額
- 驗證帳號是否存在
- 回傳 JSON 格式的餘額資訊（包含帳號、餘額、幣別）
- 若帳號不存在，回傳 404 錯誤

**回應範例**:
```json
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

**錯誤回應**:
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

#### 2. 交易記錄查詢

**端點**: `GET /api/account/{accountId}/transactions`

**業務邏輯**:
- 接收帳號 ID 作為路徑參數
- 驗證帳號是否存在
- 回傳該帳號的近期交易記錄（模擬 3 筆）
- 每筆交易包含：日期、金額、描述、交易後餘額
- 若帳號不存在，回傳 404 錯誤

**回應範例**:
```json
[
  {
    "date": "2026-03-30T08:00:00",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000.00
  },
  {
    "date": "2026-03-29T08:00:00",
    "amount": 3000,
    "description": "薪資入帳",
    "balance": 50500.00
  },
  {
    "date": "2026-03-26T08:00:00",
    "amount": -1200,
    "description": "信用卡繳費",
    "balance": 47500.00
  }
]
```

### 測試資料

| 帳號 | 戶名 | 餘額 (TWD) |
|------|------|-----------|
| ACC001 | 張先生 | 50,000.00 |
| ACC002 | 李小姐 | 120,000.00 |
| ACC003 | 王先生 | 8,500.50 |

### 技術特性

- **框架**: ASP.NET Core 6.0 Minimal API
- **依賴注入**: 內建 DI Container (Singleton)
- **資料儲存**: 記憶體內 Dictionary
- **CORS**: 允許所有來源（開發環境）
- **HTTP 伺服器**: Kestrel (Port 5000)

---

## 技術架構設計

### 目標技術堆疊

| 層級 | 技術選擇 | 版本 | 說明 |
|------|---------|------|------|
| **語言** | Java | 17 LTS | 長期支援版本 |
| **框架** | Spring Boot | 3.2.x | 最新穩定版 |
| **Web** | Spring Web MVC | 6.1.x | RESTful API 支援 |
| **建置工具** | Maven | 3.9.x | 依賴管理 |
| **HTTP 伺服器** | Tomcat (內嵌) | 10.1.x | Spring Boot 預設 |

### 專案結構設計

```
java-api/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── cathaybank/
│   │   │           └── account/
│   │   │               ├── AccountApplication.java      # 應用程式進入點
│   │   │               ├── controller/
│   │   │               │   └── AccountController.java   # REST 控制器
│   │   │               ├── service/
│   │   │               │   └── AccountService.java      # 業務邏輯
│   │   │               ├── model/
│   │   │               │   ├── BalanceResponse.java     # 餘額回應 DTO
│   │   │               │   ├── Transaction.java         # 交易記錄 DTO
│   │   │               │   └── ErrorResponse.java       # 錯誤回應 DTO
│   │   │               └── config/
│   │   │                   └── CorsConfig.java          # CORS 配置
│   │   └── resources/
│   │       └── application.properties                   # 應用程式配置
│   └── test/
│       └── java/
│           └── com/
│               └── cathaybank/
│                   └── account/
│                       ├── AccountControllerTest.java   # 控制器測試
│                       └── AccountServiceTest.java      # 服務測試
├── pom.xml                                              # Maven 配置
└── README.md                                            # 專案說明
```

### 架構模式

採用 **三層架構** (Three-Tier Architecture):

```
┌─────────────────────────────────────┐
│   Presentation Layer (Controller)   │  ← REST API 端點
├─────────────────────────────────────┤
│   Business Logic Layer (Service)    │  ← 業務邏輯處理
├─────────────────────────────────────┤
│   Data Access Layer (Repository)    │  ← 資料存取（記憶體）
└─────────────────────────────────────┘
```

### 類別設計

#### 1. AccountApplication.java
```java
@SpringBootApplication
public class AccountApplication {
    public static void main(String[] args) {
        SpringApplication.run(AccountApplication.class, args);
    }
}
```

#### 2. AccountController.java
```java
@RestController
@RequestMapping("/api/account")
public class AccountController {
    
    private final AccountService accountService;
    
    @Autowired
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }
    
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<?> getBalance(@PathVariable String accountId) {
        // 實作邏輯
    }
    
    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable String accountId) {
        // 實作邏輯
    }
}
```

#### 3. AccountService.java
```java
@Service
public class AccountService {
    
    private static final Map<String, BigDecimal> accounts = new HashMap<>();
    
    static {
        accounts.put("ACC001", new BigDecimal("50000.00"));
        accounts.put("ACC002", new BigDecimal("120000.00"));
        accounts.put("ACC003", new BigDecimal("8500.50"));
    }
    
    public BigDecimal getBalance(String accountId) {
        // 實作邏輯
    }
    
    public boolean accountExists(String accountId) {
        // 實作邏輯
    }
    
    public List<Transaction> getRecentTransactions(String accountId) {
        // 實作邏輯
    }
}
```

#### 4. Model Classes

**BalanceResponse.java**:
```java
public class BalanceResponse {
    private String accountId;
    private BigDecimal balance;
    private String currency;
    
    // Constructors, Getters, Setters
}
```

**Transaction.java**:
```java
public class Transaction {
    private LocalDateTime date;
    private BigDecimal amount;
    private String description;
    private BigDecimal balance;
    
    // Constructors, Getters, Setters
}
```

**ErrorResponse.java**:
```java
public class ErrorResponse {
    private String error;
    private String accountId;
    
    // Constructors, Getters, Setters
}
```

---

## 遷移策略

### 型別對應表

| .NET Core | Java/Spring Boot | 說明 |
|-----------|------------------|------|
| `decimal` | `BigDecimal` | 金額精度（關鍵！） |
| `DateTime` | `LocalDateTime` | 日期時間 |
| `Dictionary<K,V>` | `Map<K,V>` / `HashMap<K,V>` | 鍵值對集合 |
| `List<T>` | `List<T>` / `ArrayList<T>` | 列表集合 |
| `string` | `String` | 字串 |
| `IActionResult` | `ResponseEntity<?>` | HTTP 回應 |

### 註解對應表

| .NET Core | Java/Spring Boot | 用途 |
|-----------|------------------|------|
| `[ApiController]` | `@RestController` | REST 控制器 |
| `[Route("path")]` | `@RequestMapping("path")` | 路由映射 |
| `[HttpGet("{id}")]` | `@GetMapping("/{id}")` | GET 請求 |
| N/A | `@PathVariable` | 路徑參數 |
| N/A | `@Service` | 服務層 |
| N/A | `@Autowired` | 依賴注入 |

### 回應處理對應

| .NET Core | Java/Spring Boot | HTTP 狀態碼 |
|-----------|------------------|------------|
| `Ok(data)` | `ResponseEntity.ok(data)` | 200 |
| `NotFound(data)` | `ResponseEntity.status(404).body(data)` | 404 |

### 依賴注入對應

**.NET Core**:
```csharp
builder.Services.AddSingleton<AccountService>();
```

**Java/Spring Boot**:
```java
@Service  // 自動註冊為 Bean
public class AccountService { }

@Autowired  // 建構子注入
public AccountController(AccountService service) { }
```

---

## 驗收標準

### 功能性驗收標準

#### AC-1: API 端點相容性
- [ ] **AC-1.1**: `GET /api/account/{accountId}/balance` 端點正常運作
- [ ] **AC-1.2**: `GET /api/account/{accountId}/transactions` 端點正常運作
- [ ] **AC-1.3**: 端點路徑與 .NET 版本完全一致
- [ ] **AC-1.4**: HTTP 方法與 .NET 版本完全一致

#### AC-2: 帳戶餘額查詢功能
- [ ] **AC-2.1**: 使用有效帳號（ACC001）查詢，回傳正確餘額 50000.00
- [ ] **AC-2.2**: 使用有效帳號（ACC002）查詢，回傳正確餘額 120000.00
- [ ] **AC-2.3**: 使用有效帳號（ACC003）查詢，回傳正確餘額 8500.50
- [ ] **AC-2.4**: 回應包含 `accountId`、`balance`、`currency` 三個欄位
- [ ] **AC-2.5**: `currency` 欄位固定為 "TWD"
- [ ] **AC-2.6**: 使用無效帳號查詢，回傳 404 狀態碼
- [ ] **AC-2.7**: 404 錯誤回應包含 `error` 和 `accountId` 欄位
- [ ] **AC-2.8**: 錯誤訊息為 "帳戶不存在"

#### AC-3: 交易記錄查詢功能
- [ ] **AC-3.1**: 使用有效帳號查詢，回傳 3 筆交易記錄
- [ ] **AC-3.2**: 每筆交易包含 `date`、`amount`、`description`、`balance` 欄位
- [ ] **AC-3.3**: 交易記錄按日期降序排列（最新在前）
- [ ] **AC-3.4**: 第一筆交易為 "ATM 提款"，金額 -500
- [ ] **AC-3.5**: 第二筆交易為 "薪資入帳"，金額 3000
- [ ] **AC-3.6**: 第三筆交易為 "信用卡繳費"，金額 -1200
- [ ] **AC-3.7**: 使用無效帳號查詢，回傳 404 狀態碼
- [ ] **AC-3.8**: 404 錯誤回應包含 `error` 和 `accountId` 欄位

#### AC-4: 資料一致性
- [ ] **AC-4.1**: 三個測試帳號（ACC001, ACC002, ACC003）資料完全相同
- [ ] **AC-4.2**: 金額精度保持小數點後兩位
- [ ] **AC-4.3**: 交易後餘額計算正確
- [ ] **AC-4.4**: 日期格式符合 ISO 8601 標準

### 非功能性驗收標準

#### AC-5: 效能要求
- [ ] **AC-5.1**: API 回應時間 < 100ms（本地測試）
- [ ] **AC-5.2**: 支援並發請求（至少 10 個同時請求）
- [ ] **AC-5.3**: 記憶體使用穩定，無記憶體洩漏

#### AC-6: 程式碼品質
- [ ] **AC-6.1**: 遵循 Java 命名慣例（駝峰式命名）
- [ ] **AC-6.2**: 類別和方法包含 Javadoc 註解
- [ ] **AC-6.3**: 程式碼通過 SonarLint 靜態分析（無重大問題）
- [ ] **AC-6.4**: 單元測試覆蓋率 ≥ 80%
- [ ] **AC-6.5**: 所有公開方法都有對應的測試案例

#### AC-7: 配置與部署
- [ ] **AC-7.1**: 應用程式可透過 `mvn spring-boot:run` 啟動
- [ ] **AC-7.2**: 應用程式可打包為可執行 JAR
- [ ] **AC-7.3**: 預設監聽 Port 8080（可透過配置修改）
- [ ] **AC-7.4**: CORS 配置允許所有來源（開發環境）
- [ ] **AC-7.5**: 啟動時輸出清晰的日誌訊息

#### AC-8: 文件完整性
- [ ] **AC-8.1**: README.md 包含專案說明
- [ ] **AC-8.2**: README.md 包含建置與執行指令
- [ ] **AC-8.3**: README.md 包含 API 端點說明
- [ ] **AC-8.4**: README.md 包含測試指令
- [ ] **AC-8.5**: 程式碼包含必要的註解說明

### 測試驗收標準

#### AC-9: 單元測試
- [ ] **AC-9.1**: AccountService 所有方法都有單元測試
- [ ] **AC-9.2**: AccountController 所有端點都有單元測試
- [ ] **AC-9.3**: 測試涵蓋正常情境和異常情境
- [ ] **AC-9.4**: 所有測試都能通過（`mvn test`）

#### AC-10: 整合測試
- [ ] **AC-10.1**: 使用 MockMvc 測試完整的 HTTP 請求/回應
- [ ] **AC-10.2**: 測試 JSON 序列化/反序列化
- [ ] **AC-10.3**: 測試錯誤處理機制

---

## 實作計畫

### 階段一：專案初始化（預估 1 小時）

**任務清單**:
1. 建立 Maven 專案結構
2. 配置 `pom.xml`（Spring Boot 依賴）
3. 建立基本的套件結構
4. 配置 `application.properties`
5. 建立 `AccountApplication.java` 主程式

**交付物**:
- 可啟動的 Spring Boot 應用程式
- 基本專案結構

### 階段二：Model 層實作（預估 30 分鐘）

**任務清單**:
1. 建立 `Transaction.java` 類別
2. 建立 `BalanceResponse.java` 類別
3. 建立 `ErrorResponse.java` 類別
4. 加入 Getter/Setter 和建構子
5. 加入 Javadoc 註解

**交付物**:
- 完整的 Model 類別
- 單元測試（驗證 Getter/Setter）

### 階段三：Service 層實作（預估 1 小時）

**任務清單**:
1. 建立 `AccountService.java` 類別
2. 實作 `getBalance()` 方法
3. 實作 `accountExists()` 方法
4. 實作 `getRecentTransactions()` 方法
5. 初始化測試資料（靜態區塊）
6. 撰寫單元測試

**交付物**:
- 完整的 Service 層實作
- 單元測試覆蓋率 ≥ 80%

### 階段四：Controller 層實作（預估 1.5 小時）

**任務清單**:
1. 建立 `AccountController.java` 類別
2. 實作 `getBalance()` 端點
3. 實作 `getTransactions()` 端點
4. 加入錯誤處理邏輯
5. 撰寫控制器測試（MockMvc）

**交付物**:
- 完整的 Controller 層實作
- 整合測試

### 階段五：配置與優化（預估 1 小時）

**任務清單**:
1. 建立 `CorsConfig.java`
2. 配置 CORS 策略
3. 調整 `application.properties`（Port, 日誌等）
4. 加入啟動日誌訊息
5. 效能測試與優化

**交付物**:
- 完整的配置檔案
- 效能測試報告

### 階段六：文件與驗收（預估 1 小時）

**任務清單**:
1. 撰寫 `README.md`
2. 加入 API 使用範例
3. 執行完整的驗收測試
4. 修正發現的問題
5. 最終程式碼審查

**交付物**:
- 完整的專案文件
- 驗收測試報告

### 總預估時間：6 小時

---

## 風險評估與緩解

### 風險矩陣

| 風險 | 機率 | 影響 | 等級 | 緩解策略 |
|------|------|------|------|---------|
| 金額精度遺失 | 中 | 高 | **高** | 使用 `BigDecimal` 並撰寫精度測試 |
| 日期格式不一致 | 低 | 中 | 中 | 使用 `LocalDateTime` 並配置 Jackson |
| API 回應格式差異 | 中 | 高 | **高** | 撰寫整合測試比對 JSON 輸出 |
| 依賴版本衝突 | 低 | 中 | 中 | 使用 Spring Boot BOM 管理版本 |
| 效能下降 | 低 | 低 | 低 | 進行效能基準測試 |

### 關鍵風險詳細說明

#### 風險 1: 金額精度遺失

**描述**: Java 的 `double` 或 `float` 無法精確表示金額，可能導致計算誤差。

**緩解措施**:
- ✅ 使用 `BigDecimal` 類別處理所有金額
- ✅ 在測試中驗證精度（小數點後兩位）
- ✅ 使用 `BigDecimal` 的字串建構子避免精度問題

**範例**:
```java
// ❌ 錯誤：使用 double
double balance = 8500.50;

// ✅ 正確：使用 BigDecimal
BigDecimal balance = new BigDecimal("8500.50");
```

#### 風險 2: API 回應格式差異

**描述**: JSON 序列化可能產生與 .NET 不同的格式（欄位順序、日期格式等）。

**緩解措施**:
- ✅ 使用 Jackson 配置統一的序列化規則
- ✅ 撰寫整合測試比對完整的 JSON 輸出
- ✅ 使用 `@JsonProperty` 註解確保欄位名稱一致

**範例**:
```java
@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
private LocalDateTime date;
```

---

## 測試策略

### 測試金字塔

```
        ╱╲
       ╱  ╲
      ╱ E2E ╲         ← 端對端測試（手動）
     ╱────────╲
    ╱          ╲
   ╱ Integration╲     ← 整合測試（MockMvc）
  ╱──────────────╲
 ╱                ╲
╱   Unit Tests     ╲  ← 單元測試（JUnit 5）
────────────────────
```

### 單元測試

**測試框架**: JUnit 5 + Mockito

**測試範圍**:
- AccountService 所有方法
- Model 類別的 Getter/Setter
- 邊界條件測試

**範例測試案例**:
```java
@Test
void testGetBalance_ValidAccount_ReturnsCorrectBalance() {
    // Given
    String accountId = "ACC001";
    
    // When
    BigDecimal balance = accountService.getBalance(accountId);
    
    // Then
    assertEquals(new BigDecimal("50000.00"), balance);
}

@Test
void testGetBalance_InvalidAccount_ReturnsZero() {
    // Given
    String accountId = "ACC999";
    
    // When
    BigDecimal balance = accountService.getBalance(accountId);
    
    // Then
    assertEquals(BigDecimal.ZERO, balance);
}
```

### 整合測試

**測試框架**: Spring Boot Test + MockMvc

**測試範圍**:
- 完整的 HTTP 請求/回應流程
- JSON 序列化/反序列化
- 錯誤處理機制

**範例測試案例**:
```java
@Test
void testGetBalance_ValidAccount_Returns200() throws Exception {
    mockMvc.perform(get("/api/account/ACC001/balance"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountId").value("ACC001"))
        .andExpect(jsonPath("$.balance").value(50000.00))
        .andExpect(jsonPath("$.currency").value("TWD"));
}

@Test
void testGetBalance_InvalidAccount_Returns404() throws Exception {
    mockMvc.perform(get("/api/account/ACC999/balance"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("帳戶不存在"))
        .andExpect(jsonPath("$.accountId").value("ACC999"));
}
```

### 手動測試

**測試工具**: curl / Postman

**測試案例**:

1. **測試餘額查詢（成功）**:
```bash
curl http://localhost:8080/api/account/ACC001/balance
```

預期輸出:
```json
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

2. **測試餘額查詢（失敗）**:
```bash
curl http://localhost:8080/api/account/ACC999/balance
```

預期輸出:
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

3. **測試交易記錄查詢**:
```bash
curl http://localhost:8080/api/account/ACC001/transactions
```

預期輸出:
```json
[
  {
    "date": "2026-03-30T...",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000.00
  },
  ...
]
```

---

## 附錄

### A. Maven 依賴配置

```xml
<dependencies>
    <!-- Spring Boot Starter Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Boot Starter Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### B. application.properties 配置

```properties
# 伺服器配置
server.port=8080

# 應用程式名稱
spring.application.name=account-api

# 日誌配置
logging.level.root=INFO
logging.level.com.cathaybank.account=DEBUG

# JSON 配置
spring.jackson.serialization.write-dates-as-timestamps=false
spring.jackson.time-zone=Asia/Taipei
```

### C. 參考資源

- [Spring Boot 官方文件](https://spring.io/projects/spring-boot)
- [Spring Web MVC 文件](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Java BigDecimal 最佳實踐](https://docs.oracle.com/javase/8/docs/api/java/math/BigDecimal.html)
- [RESTful API 設計指南](https://restfulapi.net/)

### D. 版本歷史

| 版本 | 日期 | 作者 | 變更說明 |
|------|------|------|---------|
| 1.0 | 2026-03-31 | Bob AI | 初始版本 |

---

## 結論

本設計文件提供了將 .NET Core 帳戶查詢 API 遷移至 Java/Spring Boot 的完整藍圖。透過詳細的驗收標準、實作計畫和測試策略，確保遷移過程的品質和效率。

**關鍵成功因素**:
1. ✅ 嚴格遵循驗收標準
2. ✅ 使用 `BigDecimal` 確保金額精度
3. ✅ 完整的測試覆蓋率
4. ✅ 保持 API 相容性
5. ✅ 清晰的文件說明

**下一步行動**:
1. 審查並批准本設計文件
2. 開始階段一：專案初始化
3. 按照實作計畫逐步完成遷移
4. 執行完整的驗收測試
5. 部署並監控新系統

---

**文件狀態**: ✅ 已完成  
**最後更新**: 2026-03-31  
**建立者**: Bob AI