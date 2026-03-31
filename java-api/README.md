# 帳戶查詢 API (Java/Spring Boot 版本)

## 專案說明

這是從 .NET Core 遷移到 Java/Spring Boot 的實作版本。此專案展示了一個完整的 RESTful API 設計，提供帳戶餘額查詢和交易記錄查詢功能。

## 專案結構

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
│                       └── (測試檔案)
├── pom.xml                                              # Maven 配置
└── README.md                                            # 本檔案
```

## 技術堆疊

- **語言**: Java 17 LTS
- **框架**: Spring Boot 3.2.3
- **Web**: Spring Web MVC
- **建置工具**: Maven 3.9.x
- **HTTP 伺服器**: Tomcat (內嵌)

## 業務功能

### 1. 查詢帳戶餘額

**端點**: `GET /api/account/{accountId}/balance`

**業務邏輯**:
- 根據帳號查詢當前餘額
- 回傳帳號、餘額和幣別（TWD）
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

### 2. 查詢交易記錄

**端點**: `GET /api/account/{accountId}/transactions`

**業務邏輯**:
- 查詢指定帳號的近期交易（模擬 3 筆交易）
- 回傳交易日期、金額、描述和交易後餘額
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

## 測試資料

專案使用記憶體內的 Map 模擬帳戶資料：

| 帳號 | 戶名 | 餘額 (TWD) |
|------|------|-----------|
| ACC001 | 張先生 | 50,000.00 |
| ACC002 | 李小姐 | 120,000.00 |
| ACC003 | 王先生 | 8,500.50 |

## 環境需求

- **Java**: JDK 17 或更高版本
- **Maven**: 3.6.0 或更高版本

## 建置與執行

### 1. 編譯專案

```bash
mvn clean compile
```

### 2. 執行測試

```bash
mvn test
```

### 3. 啟動應用程式

```bash
mvn spring-boot:run
```

應用程式將在 `http://localhost:8080` 啟動。

### 4. 打包為 JAR

```bash
mvn clean package
```

執行打包後的 JAR：

```bash
java -jar target/account-api-1.0.0.jar
```

## API 測試

### 使用 curl 測試

#### 1. 測試餘額查詢（成功）

```bash
curl http://localhost:8080/api/account/ACC001/balance
```

預期輸出：
```json
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

#### 2. 測試餘額查詢（失敗）

```bash
curl http://localhost:8080/api/account/ACC999/balance
```

預期輸出：
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

#### 3. 測試交易記錄查詢

```bash
curl http://localhost:8080/api/account/ACC001/transactions
```

預期輸出：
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

### 使用 Postman 測試

1. 建立新的 GET 請求
2. 輸入 URL：`http://localhost:8080/api/account/ACC001/balance`
3. 點擊 Send
4. 查看回應結果

## 架構設計

### 三層架構

```
┌─────────────────────────────────────┐
│   Presentation Layer (Controller)   │  ← REST API 端點
├─────────────────────────────────────┤
│   Business Logic Layer (Service)    │  ← 業務邏輯處理
├─────────────────────────────────────┤
│   Data Access Layer (Repository)    │  ← 資料存取（記憶體）
└─────────────────────────────────────┘
```

### 關鍵設計決策

#### 1. 使用 BigDecimal 處理金額

```java
// ✅ 正確：使用 BigDecimal 確保精度
private static final Map<String, BigDecimal> accounts = new HashMap<>();
accounts.put("ACC001", new BigDecimal("50000.00"));
```

**原因**: `BigDecimal` 提供精確的十進位運算，避免浮點數精度問題。

#### 2. 依賴注入

```java
@Autowired
public AccountController(AccountService accountService) {
    this.accountService = accountService;
}
```

**原因**: 使用建構子注入提高可測試性和程式碼品質。

#### 3. RESTful 設計

- 使用 HTTP 動詞（GET）表示操作
- 使用路徑參數傳遞資源 ID
- 使用適當的 HTTP 狀態碼（200, 404）

## 與 .NET Core 版本的對應

### 型別對應

| .NET Core | Java/Spring Boot | 說明 |
|-----------|------------------|------|
| `decimal` | `BigDecimal` | 金額精度 |
| `DateTime` | `LocalDateTime` | 日期時間 |
| `Dictionary<K,V>` | `HashMap<K,V>` | 鍵值對集合 |
| `List<T>` | `ArrayList<T>` | 列表集合 |
| `IActionResult` | `ResponseEntity<?>` | HTTP 回應 |

### 註解對應

| .NET Core | Java/Spring Boot | 用途 |
|-----------|------------------|------|
| `[ApiController]` | `@RestController` | REST 控制器 |
| `[Route("path")]` | `@RequestMapping("path")` | 路由映射 |
| `[HttpGet("{id}")]` | `@GetMapping("/{id}")` | GET 請求 |
| N/A | `@PathVariable` | 路徑參數 |
| N/A | `@Service` | 服務層 |
| N/A | `@Autowired` | 依賴注入 |

## 配置說明

### application.properties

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

### CORS 配置

專案配置了 CORS 以允許跨來源請求（適用於開發環境）：

```java
@Configuration
public class CorsConfig {
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("*")
                        .allowedMethods("*")
                        .allowedHeaders("*");
            }
        };
    }
}
```

**注意**: 生產環境應該限制允許的來源。

## 常見問題

### Q1: 如何修改伺服器 Port？

在 `application.properties` 中修改：

```properties
server.port=9090
```

### Q2: 如何新增測試帳戶？

在 `AccountService.java` 的靜態初始化區塊中新增：

```java
static {
    accounts.put("ACC001", new BigDecimal("50000.00"));
    accounts.put("ACC004", new BigDecimal("75000.00"));  // 新增帳戶
}
```

### Q3: 如何啟用詳細日誌？

在 `application.properties` 中設定：

```properties
logging.level.com.cathaybank.account=TRACE
```

### Q4: 如何連接真實資料庫？

1. 加入資料庫依賴（如 Spring Data JPA）
2. 建立 Entity 類別
3. 建立 Repository 介面
4. 修改 Service 使用 Repository

## 效能考量

- **記憶體使用**: 使用靜態 Map 儲存資料，適合小型測試專案
- **並發處理**: Spring Boot 預設使用執行緒池處理請求
- **回應時間**: 本地測試通常 < 50ms

## 安全性考量

- **輸入驗證**: 目前未實作，生產環境應加入
- **認證授權**: 目前未實作，生產環境應加入 Spring Security
- **CORS**: 目前允許所有來源，生產環境應限制

## 未來改進方向

1. ✅ 加入單元測試和整合測試
2. ✅ 連接真實資料庫（PostgreSQL/MySQL）
3. ✅ 實作認證和授權機制
4. ✅ 加入 API 文件（Swagger/OpenAPI）
5. ✅ 實作日誌記錄和監控
6. ✅ 加入快取機制（Redis）
7. ✅ 實作分頁功能

## 參考資源

- [Spring Boot 官方文件](https://spring.io/projects/spring-boot)
- [Spring Web MVC 文件](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Java BigDecimal 最佳實踐](https://docs.oracle.com/javase/8/docs/api/java/math/BigDecimal.html)
- [RESTful API 設計指南](https://restfulapi.net/)

## 授權

本專案僅供學習和示範用途。

## 聯絡資訊

如有問題或建議，請透過 GitHub Issues 回報。

---

**專案狀態**: ✅ 已完成  
**版本**: 1.0.0  
**最後更新**: 2026-03-31  
**建立者**: Bob AI

Made with Bob
