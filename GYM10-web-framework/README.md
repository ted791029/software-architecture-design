# 魔王題——Web Framework

## 📌 系統簡介
本專案從零打造一套 **Web Framework**，讓開發者只需撰寫 Controller 與業務邏輯，就能提供 HTTP API。框架負責路由、參數綁定、序列化與解序列化、異常處理，並以 **IoC 容器** 管理物件的相依性與生命週期。

為了驗證框架的易用性與擴充性，專案另以這套框架實作了一個 **會員系統**，支援註冊、登入、修改名稱與查詢會員。

---

## 🛠️ 核心規則與系統功能

### 1. 會員系統 API
| 功能 | 請求 | 成功回應 |
| :--- | :--- | :--- |
| **註冊** | `POST /api/users`，主體為 `email`、`name`、`password` | `200`，會員資料 |
| **登入** | `POST /api/users/login`，主體為 `email`、`password` | `200`，會員資料與 `token` |
| **修改名稱** | `PATCH /api/users/{userId}`，主體為 `newName`，需登入 | `204`，沒有主體 |
| **查詢會員** | `GET /api/users?keyword={keyword}`，需登入 | `200`，名稱包含 `keyword` 的會員；省略 `keyword` 則回傳全部會員 |

- `email` 需為 4～32 字的電子郵件格式，`name` 與 `password` 需為 5～32 字。
- 需登入的功能必須帶上 `Authorization: Bearer {token}`。

| 失敗情境 | 狀態碼 | 回應主體 |
| :--- | :--- | :--- |
| 電子郵件已被註冊 | `400` | `Duplicate email` |
| 註冊資料格式不符 | `400` | `Registration's format incorrect.` |
| 登入資料格式不符 | `400` | `Login's format incorrect.` |
| 電子郵件或密碼錯誤 | `400` | `Credentials Invalid` |
| 新名稱格式不符 | `400` | `Name's format invalid.` |
| 權杖缺少或無效 | `401` | `Can't authenticate who you are.` |
| 修改其他會員的名稱 | `403` | `Forbidden` |

### 2. 框架功能
| 功能 | 說明 |
| :--- | :--- |
| **路由** | 依 HTTP 方法與路徑找到對應的 Controller 方法，支援路徑變數（`/users/{userId}`）與查詢參數 |
| **參數綁定** | 以 `@RequestBody`、`@PathVariable`、`@RequestParam`、`@RequestHeader` 取得請求內容，並轉換成方法參數的型別 |
| **序列化 / 解序列化** | 依 `Content-Type` 轉換主體，內建 JSON、XML 與純文字；遇到不支援的類型回應 `500` |
| **異常處理** | 把例外轉換成 HTTP 回應，沒有對應規則的例外一律回應 `500` 與例外訊息 |
| **IoC 容器** | 以建構子注入相依物件，並依 Scope 管理生命週期，第一次使用時才建立實體 |

框架內建的路由錯誤回應如下：
- `404`：`Cannot find the path "/api/notfound"`
- `405`：`The method "DELETE" is not allowed on the path "/api/users"`

### 3. 物件的生命週期 (Scope)
| Scope | 說明 |
| :--- | :--- |
| **Singleton**（預設） | 整個程式只有一個實體 |
| **Prototype** | 每次取得都建立新的實體 |
| **HttpRequest** | 同一個 HTTP 請求中共用一個實體 |

---

## 🎯 設計需求（非功能性需求）

- **框架與應用程式分離**：`framework` 不依賴 `app`，可用於開發其他 Web 應用程式。
- **隱藏第三方技術**：HTTP 伺服器、Jackson 與資料庫等技術皆包在插件中，抽換時不需修改框架核心與 Controller。
- **行為可擴充**：新增序列化格式、例外處理規則、參數綁定方式、型別轉換或 Scope 時，不需修改框架核心。
- **易用性**：開發者以 annotation 宣告用途，由框架掃描並完成組裝。

---

## 🧩 設計架構

### 1. Package 劃分
| Package | 內容 |
| :--- | :--- |
| `framework` | `WebApplicationFacade`，開發者使用框架的入口 |
| `framework.core` | 框架核心：HTTP 模型、IoC 容器、路由、序列化、伺服器引擎的抽象與各種 annotation |
| `framework.scanner` | 掃描類別、解析 annotation，並將結果設定到框架 |
| `framework.resolver`、`framework.converter` | 內建的參數綁定與型別轉換 |
| `framework.scope`、`framework.exceptionhandle` | 內建的 Scope 與例外處理 |
| `framework.plugins` | 第三方技術的轉接器：HTTP 伺服器、Jackson、JDK 動態代理與資料庫 |
| `app` | 以框架實作的會員系統 |

### 2. Force 與對應的設計
| Force | 採用的設計 | 對應類別 |
| :--- | :--- | :--- |
| 取得元件的行為依生命週期而異，且會持續新增 | **策略模式 (Strategy)** | `ScopeStrategy` 的實作，例如 `SingletonScope`、`PrototypeScope`、`HttpRequestScope` |
| 使用第三方套件，但其介面與框架不相容且無法修改 | **轉接器模式 (Adapter)** | `HttpServerAdapter`、`ObjectMapperAdapter`、`XmlMapperAdapter`、`JDKDynamicProxyComponentAdapter` |
| 必須逐一比對輸入才知道該由誰處理，且處理方式會持續新增 | **責任鏈模式 (Chain of Responsibility)** | `ExceptionResponseHandler`、`ArgumentResolver`、`TypeConverter` |
| 框架由許多物件組成，但開發者只想簡單地使用 | **門面模式 (Facade)** | `WebApplicationFacade` |
| 各種 annotation 的解析與設定流程相同，只有部分內容不同 | **樣板方法模式 (Template Method)** | `AbstractParser`、`AbstractConfigurer` |
| 長生命週期的元件持有短生命週期的元件時，每次使用前都要重新判斷 Scope | **代理人模式 (Proxy)** | `ComponentProxy`、`ProxyMode` |
| 組合 annotation（例如 `@GetMapping`）的屬性需覆寫內層 annotation（`@RequestMapping`）的屬性 | **代理人模式 (Proxy)** | `AnnotationProxy`、`MergedAnnotation` |
| 依 `Content-Type` 動態選擇格式，且會持續新增 | **註冊表 (Registry)** | `SerializerRegistry`、`DeserializerRegistry` |

### 3. 啟動流程
1. `WebApplicationFacade` 建立 IoC 容器，並註冊框架內建的元件。
2. 呼叫 `scan("app")` 時，`ClassScanner` 找出 package 中的類別，由各個 `Parser` 將 annotation 解析成 metadata。
3. 各個 `Configurer` 依 metadata 將元件註冊到容器，並設定序列化、例外處理、型別轉換、參數綁定與路由。
4. 呼叫 `start()` 啟動 HTTP 伺服器。

### 4. 請求的處理流程
1. `HttpHandlerAdapter` 將收到的請求交給 `EngineRequestHandler`，轉換成框架的 `HTTPRequest`。
2. `Router` 依方法與路徑找到路由，並從容器取得 Controller。
3. `HandlerMethod` 以 `ArgumentResolver` 與 `TypeConverter` 準備參數，再呼叫 Controller 方法。
4. 依 `produces` 將回傳值序列化：方法的設定優先於類別的設定，兩者皆未設定時使用 `application/json`。
5. 過程中若拋出例外，由 `ExceptionResponseHandler` 轉換成對應的回應。

### 5. 如何使用框架
```java
@RestController
@RequestMapping(path = "/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {   // 由容器注入
        this.orderService = orderService;
    }

    @GetMapping(path = "/{orderId}")
    public Order find(@PathVariable("orderId") UUID orderId) {
        return orderService.find(orderId);
    }
}
```
```java
WebApplicationFacade application = new WebApplicationFacade(new HttpServerAdapter(8080));
application.scan("shop");
application.start();
```

### 6. 如何擴充框架
擴充時只要在被掃描的 package 中新增類別並加上 annotation，框架就會自動套用：

| 擴充項目 | 做法 |
| :--- | :--- |
| **例外處理規則** | 繼承 `ExceptionResponseHandler`，加上 `@ExceptionHandler` |
| **型別轉換** | 繼承 `framework.core.router.TypeConverter`，加上 `@TypeConverter` |
| **參數綁定** | 繼承 `framework.core.router.ArgumentResolver`，加上 `@ArgumentResolver` |
| **序列化格式** | 實作 `Serializer`、`Deserializer`，加上 `@Serialization` |
| **Scope** | 實作 `ScopeStrategy`，並在元件加上 `@Scope(自訂的 Scope.class)` |

以上方範例使用的 `UUID` 參數為例，框架原本不支援這個型別，新增以下類別即可：
```java
@framework.core.annotation.meta.TypeConverter
public class UuidConverter extends framework.core.router.TypeConverter {
    public UuidConverter() {
        super(UUID.class);
    }

    @Override
    protected Object handling(String value, Class<?> type) {
        return UUID.fromString(value);
    }
}
```

---

## 📊 OOA / OOD 設計與 UML 架構

### 1. OOA 分析階段圖
* **檔案連結**：[OOA UML 圖檔](./docs/ooa_uml.png)
* **說明**：
  * **Force-行為變動性**：取得元件的方式依 Scope 而異，例外轉換成回應的方式也依例外類型而異。
  * **Force-相容性**：HTTP 伺服器與序列化技術來自第三方套件，無法要求它們實作框架的介面。
  * **Force-擴充性 (OCP)**：新增 Scope、序列化格式或例外處理規則時，能夠不修改框架核心。
  * **Problem**：若框架核心直接依賴特定的技術與規則，每次擴充都必須修改既有的程式碼。

### 2. OOD 設計階段圖
* **檔案連結**：[OOD UML 圖檔](./docs/ood_uml.png)、[PlantUML 原始檔](./docs/ood_uml.puml)
* **歷史紀錄**：設計過程中的舊版 OOD 圖保存在 [`docs/歷史紀錄/`](./docs/歷史紀錄/)，記錄了逐步察覺的 Forces：
  * [v1](./docs/歷史紀錄/OOD_v1.png)：已套用策略、轉接器與責任鏈模式。使用框架時必須組裝許多物件，**Force-結構複雜性** 與 **Force-易用性** 衝突，因此導入門面模式。
  * [v2](./docs/歷史紀錄/OOD_v2.png)：開發者仍須逐一註冊元件與路由，為了提高 **易用性**，改以 annotation 宣告並由框架掃描。
  * [v3](./docs/歷史紀錄/OOD_v3.png)：各個 Parser 與 Configurer 的流程有部分 **程式重複**，因此導入樣板方法模式；組合 annotation 的屬性需要與內層合併，因此導入 annotation 的代理。
  * [v4](./docs/歷史紀錄/OOD_v4.png)：Scope 只在第一次建立時判斷，長生命週期的元件會一直持有舊的短生命週期元件。**Force-控制存取** 與 **Force-相容性**（保留原本的 `Component`）衝突，因此導入元件的代理。同時改善 annotation 的解析：避免每次都遞迴取得屬性值，並允許內外層的屬性名稱不同。
  * [v5](./docs/歷史紀錄/OOD_v5.png)：JDK 的 `InvocationHandler` 無法修改，因此以轉接器包裝動態代理；`HTTPMethod` 與 `StatusCode` 由列舉改為可擴充的類別；參數綁定與型別轉換原本以 `if` 逐一比對，因此改為責任鏈模式。

### 3. 系統循序圖 (Sequence Diagram)
* **檔案連結**：[循序圖圖檔](./docs/ood_sequence_diagram.png)
* **說明**：分為兩段，第一段描繪 `App.start()` 的初始化、掃描與啟動，第二段描繪一次 HTTP 請求從接收、路由、綁定參數到回應的過程，以及發生例外時的處理方式。

---

## ▶️ 執行方式

需要 Java 17 與 Maven。

### 1. 啟動會員系統
```bash
mvn compile exec:java
```
也可以直接在 IDE 執行 `app.App`。伺服器會使用 `8080` 埠，啟動前請確認沒有被其他程式占用；要更換時請修改 [`App.java`](./src/main/java/app/App.java) 的 `DEFAULT_PORT`。

- 會員資料存放在 H2 記憶體資料庫，程式結束後就會清空。
- 框架只會掃描資料夾中的類別檔，因此打包成 jar 後無法直接執行。

### 2. 呼叫 API
```bash
# 註冊
curl -X POST http://localhost:8080/api/users \
  -H "content-type: application/json" \
  -d '{"email":"johnny@example.com","name":"johnny","password":"password1"}'

# 登入，取得 token
curl -X POST http://localhost:8080/api/users/login \
  -H "content-type: application/json" \
  -d '{"email":"johnny@example.com","password":"password1"}'

# 查詢會員
curl "http://localhost:8080/api/users?keyword=john" \
  -H "Authorization: Bearer {token}"
```
查詢的回應：
```json
[{"id":1,"email":"johnny@example.com","name":"johnny"}]
```

### 3. 執行測試
```bash
mvn test
```
測試會在隨機的埠啟動會員系統，再以 HTTP 請求驗證各項功能，不會占用 `8080` 埠。共有 103 個測試，其中 3 個目前標記為 `@Disabled`，因為實作與題目的規格不同：

| 規格 | 目前的實作 |
| :--- | :--- |
| 權杖長度為 36～60 字 | 使用 JWT，長度約 140 字 |
| 每次登入取得的權杖不重複 | 同一秒內登入兩次會取得相同的權杖 |
| 註冊的回應只有 `id`、`email` 與 `name` | 額外回傳 `token` |
