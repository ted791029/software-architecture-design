# 裝飾者模式——服務探索/負載平衡機制

## 📌 系統簡介
本專案為一個支援多種機制搭配的 **Http Client 套件**。使用者以 HTTP GET 請求某個網址時，可以自由決定要開啟「服務探索」、「負載平衡」、「黑名單」中的哪些機制，以及它們的執行順序。

本專案透過 **裝飾者模式 (Decorator Pattern)**，把每一種機制做成可以層層包裝的裝飾者，讓機制能任意排列組合，不需要為每種組合各寫一個類別；擴充新的機制或新的 Http Client 實作時，也不需要修改既有的套件程式碼。

實際的 HTTP 協定不在本專案範圍內，以 `FakeHttpClient` 模擬請求的成功與失敗。

---

## 🛠️ 核心規則與系統功能

### 1. 支援的機制
| 機制 | 說明 |
| :--- | :--- |
| **服務探索 (Service Discovery)** | 依對照表把 Host 轉換成仍然有效的 IP 序列。請求失敗時，該 IP 會暫時失效 10 分鐘，之後自動恢復為可選擇的狀態。 |
| **負載平衡 (Load Balancing)** | 以輪流 (Round Robin) 的方式，從目前的候選 Host 中依序選出一個。 |
| **黑名單 (Blacklist)** | 請求網址的原始 Host 若在黑名單中，就中止請求並拋出例外。 |

### 2. 機制的排列組合
三種機制可以任意排列、只取其中幾項，或完全不啟用。順序不同時，運作結果也可能不同：

| 步驟 | 服務探索 → 負載平衡 → 黑名單 | 黑名單 → 負載平衡 → 服務探索 |
| :---: | :--- | :--- |
| 1 | 探索到多個有效 IP | 檢查原始 Host 是否在黑名單中 |
| 2 | 從多個 IP 中輪流選出一個 | 只有原始 Host 一個選項，直接選擇它 |
| 3 | 檢查原始 Host 是否在黑名單中 | 探索到多個有效 IP |
| 4 | 對選出的 IP 送出請求 | 預設對第一個有效 IP 送出請求 |

### 3. 模擬用的 Http Client
`FakeHttpClient` 不會真的送出請求，而是把網址的 Host 換成候選序列中的第一項，再隨機回傳狀態碼 `200`（成功）或 `400`（失敗），並將結果印在 Console 上。

---

## 🎯 設計需求（非功能性需求）

- **自由組合**：Client 可以任意決定要支援哪些機制與順序，每一個機制都依照同一套邏輯運行。
- **機制擴充性 (OCP)**：擴充新的 Http Client 機制時，無需修改既有套件程式碼。
- **實作擴充性 (OCP)**：新增 `FakeHttpClient` 以外的 Http Client 實作時，無需修改既有套件程式碼。
- **避免重複程式碼**：程式碼中不能有超過 3 行的重複程式行為。

---

## 🧩 設計架構

### 1. 裝飾者模式的角色
| 角色 | 對應類別 | 職責 |
| :--- | :--- | :--- |
| **Component** | `Httpclient` | 定義 `sendRequest(HttpRequest)` 介面 |
| **Concrete Component** | `FakeHttpClient` | 最內層的實作，負責送出（模擬的）請求 |
| **Decorator** | `HttpProcessor` | 實作 `Httpclient`，並以 `next` 持有下一個 `Httpclient` |
| **Concrete Decorator** | `ServiceDiscovery`、`LoadBalancing`、`Blacklist` | 各自實作一種機制 |

`HttpProcessor.sendRequest()` 把共同流程固定下來，各機制只需覆寫自己的部分：
1. 呼叫 `handle(request)`，執行該機制的前置處理（必須實作）。
2. 呼叫 `next.sendRequest(request)`，交給下一層。
3. 呼叫 `postSendRequest(...)`，依回應做後續處理（預設不做事，目前只有 `ServiceDiscovery` 覆寫它來更新 IP 的有效狀態）。

### 2. 機制之間如何傳遞結果
各機制不直接認識彼此，而是透過 `HttpRequest` 的 `processedHosts`（候選 Host 序列）溝通。它的初始值只有原始 Host 一項：
- `ServiceDiscovery` 將它換成所有有效的 IP。
- `LoadBalancing` 從中選出一項，縮減成只有一個元素的序列。
- `FakeHttpClient` 固定取第一項送出請求。

因此不論機制以什麼順序排列，都能順利銜接。

### 3. 其他類別
| 類別 | 職責 |
| :--- | :--- |
| `HttpClientConfigurator` | 讀取設定檔，轉換成 Host 對照表與黑名單 |
| `HostManager` | 保存 Host 對照表與黑名單，供各機制查詢 |
| `IP` | 記錄 IP 位址、是否有效與失效時間，由 `checkStatus()` 判斷目前能否使用 |

---

## ⚙️ 設定檔

| 設定檔 | 格式 | 範例 |
| :--- | :--- | :--- |
| [`host.conf`](./src/main/resources/host.conf) | 每行一個 Host，冒號後為以逗號分隔的 IP 序列 | `example01.com: 10.0.1.1, 10.0.1.2, 10.0.1.3` |
| [`blacklist.conf`](./src/main/resources/blacklist.conf) | 每行一個黑名單 Host | `example03.com` |

---

## 📊 OOA / OOD 設計與 UML 架構

### 1. OOA 分析階段圖
* **檔案連結**：[OOA UML 圖檔](./docs/ooa_uml.png)
* **說明**：
  * **Force-BV（N+1 變化型）**：行為分為兩個階段依序執行。階段一可執行 Service Discovery、Load Balancing、Blacklist 的任意排列組合，階段二再執行 `sendRequest` 行為。
  * **Force-組合爆炸**：N+1 種變化會形成非常多種行為組合，若將每一種組合封裝至一個類別，類別數量會指數級增加，難以維護。
  * **Force-擴充性 (OCP)**：擴充階段一或階段二的行為時，不必修改既有的 `FakeHttpClient`。
  * **Problem**：若把三種機制都寫在 `FakeHttpClient` 中，就無法自由組合，每新增一種機制也都必須修改它。

### 2. OOD 設計階段圖
* **檔案連結**：[OOD UML 圖檔](./docs/ood_uml.png)
* **說明**：
  * 導入 **Decorator Pattern**：`HttpProcessor`（圖中橘色）與 `FakeHttpClient`（圖中綠色）皆實作 `HttpClient` 介面（程式中為 `Httpclient`），`HttpProcessor` 再以 `next` 關聯持有另一個 `HttpClient`，因此可以一層包一層。
  * `ServiceDiscovery`、`LoadBalancing`、`Blacklist`（圖中黃色）繼承 `HttpProcessor`，各自實作 `handle()`。
  * `LoadBalancing` 以 Host 為 key 記錄 `lastIndex`，讓每個 Host 各自輪流。
* **歷史紀錄**：設計過程中的舊版圖保存在 [`docs/歷史紀錄/`](./docs/歷史紀錄/)（[OOA v1](./docs/歷史紀錄/OOA_v1.png)、[OOD v1](./docs/歷史紀錄/OOD_v1.png)）。

### 3. 系統循序圖 (Sequence Diagram)
* **檔案連結**：[循序圖圖檔](./docs/ood_sequence_diagram.png)
* **說明**：
  * 描繪「服務探索 → 負載平衡 → 黑名單」組合下，一次請求的執行過程。
  * `sendRequest()` 由 `ServiceDiscovery` 依序往內傳到 `LoadBalancing`、`Blacklist`，最後到達 `FakeHttpClient`；`HttpResponse` 再沿原路逐層回傳。

---

## ▶️ 執行方式

`Main` 以相對路徑 `src/main/resources/` 讀取 `host.conf` 與 `blacklist.conf`，因此執行時的工作目錄需為本專案資料夾 `GYM7-service-discovery/`。

`Main` 以兩種不同的順序組合機制，並對同一個網址各送出一次請求。第一種組合如下：
```java
// 服務探索 → 負載平衡 → 黑名單
Httpclient httpclient = new ServiceDiscovery(
        new LoadBalancing(
                new Blacklist(
                        new FakeHttpClient(), hostManager
                ), hostManager
        ), hostManager
);
httpclient.sendRequest(new HttpRequest("http://example32.com/world"));
```

第二種組合為「黑名單 → 負載平衡 → 服務探索」。兩次請求的輸出範例如下（Response 為隨機結果）：
```text
經過Service Discovery，發現有效host為: [10.0.32.1, 10.0.32.2, 10.0.32.3]
經過Load Balancing，選擇的host: 10.0.32.1
example32.com不是黑名單
Response為: 400
example32.com不是黑名單
經過Load Balancing，選擇的host: example32.com
經過Service Discovery，發現有效host為: [10.0.32.2, 10.0.32.3]
Response為: 200
```

- 此範例中第一次請求失敗，所以 `10.0.32.1` 被列為失效，第二次請求的服務探索結果中就不再出現它。
- 取消 `Main` 中「黑名單」段落的註解，改為請求 `http://example03.com/world`，即可看到黑名單中止請求並拋出例外。
