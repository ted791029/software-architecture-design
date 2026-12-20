# 魔王題——單字學習系統＆命令行程式控制反轉框架

## 📌 系統簡介
本專案為一個命令行 (CLI) 的 **單字學習系統 (Vocabulary Learning System)**：使用者可以查詢單字、管理自己的單字庫，並透過挖空拼字的測驗來複習單字。

系統由許多「場景 (Scene)」組成，每個場景都要重複處理畫面顯示、指令判讀、場景導覽與狀態清理。因此本專案的重點是把這些邏輯萃取成 **命令行程式場景控制框架**：由框架掌握執行流程，開發者只需填入每個場景不同的部分，這就是 **控制反轉 (Inversion of Control, IoC)**。

---

## 🛠️ 核心規則與系統功能

### 1. 畫面結構
每個場景的畫面由上到下分為四個部分，以 `---` 分隔：

| 部分 | 說明 |
| :--- | :--- |
| **麵包屑 (Breadcrumbs)** | 目前場景所在的階層，例如 `/ Manage words / Search words` |
| **訊息顯示窗 (Messenger)** | 場景的主要訊息，沒有訊息時不顯示 |
| **選單 (Menu)** | 可輸入的指令，以及指令對應的場景或行為 |
| **輸入提示欄 (Prompt)** | 提示使用者該輸入什麼 |

### 2. 共同行為
- 指令不區分大小寫。
- 輸入 `/ESC` 結束程式；畫面上有 `/B` 時，輸入 `/B` 可回到上一頁。在主頁面輸入 `/B` 會結束程式。
- 輸入的內容沒有作用時，直接重新顯示畫面，不顯示錯誤訊息。

### 3. 場景
| 場景 | 功能 | 狀態的生命週期 |
| :--- | :--- | :--- |
| **主頁面 (Home)** | 前往「管理單字」或「複習單字」 | 永遠不清空 |
| **管理單字 (Manage words)** | 前往查詢、新增或刪除單字 | 永遠不清空 |
| **查詢單字 (Search words)** | 顯示單字的描述與定義，並可加入單字庫 | 離開即清空 |
| **加入單字庫的結果** | 顯示加入成功的訊息 | 離開即清空 |
| **新增單字 (Add new words)** | 以逗號分隔，一次新增多個單字 | 距離 2 |
| **刪除單字 (Delete words)** | 以逗號分隔，一次刪除多個單字 | 距離 2 |
| **複習單字 (Review words)** | 顯示上一次的分數，並可開始測驗 | 離開即清空 |
| **考試出題 (Question)** | 逐題作答並計分 | 距離 3 |

**距離 D** 代表使用者回到與該場景相隔 D 層的上層場景時，才清空狀態。例如從「新增單字」回到「管理單字」（距離 1）時仍保留新增結果，再回到主頁面（距離 2）時才清空。

### 4. 複習測驗
- 依加入單字庫的順序，最多取 10 個單字出題。
- 將單字中 70%（無條件捨去）的字母挖空，並附上其中一項定義作為提示，例如 `s___d: Have or maintain an upright position, supported by one's feet.`
- 答對一題得一分，全部作答後顯示總分。

### 5. 查詢單字的手段
目前從本地的 [`dictionary.json`](./src/main/resources/dictionary.json) 查詢單字，未來可替換成爬蟲等其他手段。

---

## 🎯 設計需求（非功能性需求）

- **查詢手段可抽換**：抽換「查詢單字定義」的技術或套件時，不需修改領域模型、各場景與框架。
- **減少重複程式碼**：畫面顯示、場景導覽與生命週期由框架提供，開發者不必在每個場景重複實作。
- **場景導覽路徑圖可擴充**：新增下層場景時（例如在 Manage words 底下新增 Export words），不需修改上層場景。

---

## 🧩 設計架構

### 1. Package 劃分
| Package | 內容 |
| :--- | :--- |
| `com.ted.app.core` | 場景控制框架、領域模型（`Word`、`WordRepository` 等）與主頁面 |
| `com.ted.app.managewords` | 查詢、新增、刪除單字的場景，以及本地字典 |
| `com.ted.app.reviewwords` | 複習單字與考試出題的場景 |

### 2. Force 與對應的設計
| Force | 採用的設計 | 對應類別 |
| :--- | :--- | :--- |
| 查詢單字的技術可抽換，但第三方套件無法實作我們的介面 | **轉接器模式 (Adapter)** | `DictionaryQueryTechnique`、`LocalJsonDictionaryAdapter` |
| 選單中同時有「前往場景」與「執行行為」，且場景層層相連 | **複合模式 (Composite)** | `MenuOption`，`Scene` 可再往下展開，`Command` 為葉節點 |
| 每個選項要執行的行為不同，且會持續新增 | **指令模式 (Command)** | `Command` 的子類別，例如 `Exit`、`PreviousPage`、`StartReviewOption` |
| 場景必須在適當的時機建立，但擴充場景時不應修改框架 | **工廠方法模式 (Factory Method)** | `SceneFactory`、`DefaultMenuOptionFactory` |
| 各場景的流程相同，只有部分內容不同 | **樣板方法模式 (Template Method)** | `Scene.render()`、`Scene.handleInput()` |
| 選單由下層場景、場景自己的選項與預設選項組成 | **建造者 (Builder)** | `MenuBuilder` |

### 3. 框架的執行流程
`VocabularyLearningSystem.start()` 會重複以下步驟，直到程式結束：
1. 向 `SceneManager` 取得目前的場景。
2. 呼叫 `Scene.render()`，依序產生麵包屑、訊息、選單與提示，再顯示畫面。
3. 讀取一行輸入並呼叫 `Scene.handleInput()`：若符合選單選項就執行該選項，否則交由場景的 `handleTextInput()` 處理。

`SceneManager` 以堆疊記錄導覽路徑，每次前往或離開場景時，依各場景的 `LifecycleType` 清理狀態。

### 4. 如何新增場景
以新增 Export words 為例：
1. 在 `SceneId` 新增 `EXPORT_WORDS`。
2. 繼承 `Scene`，實作 `renderMessenger()` 與 `renderPrompt()`，並視需要覆寫 `contributeMenuOptions()`、`handleTextInput()`、`clearState()` 等方法。
3. 實作對應的 `SceneFactory`。
4. 在 `Main` 註冊並連結場景：
```java
manager.register(SceneId.EXPORT_WORDS, new ExportWordsSceneFactory());
manager.link(SceneId.MANAGE, SceneId.EXPORT_WORDS);
```

`ManageWordsScene` 不需要任何修改，選單就會自動出現 `[/4] Export words`。

更多設計上的考量請參考 [設計重點](./docs/設計重點.md)。

---

## 📊 OOA / OOD 設計與 UML 架構

### 1. OOA 分析階段圖
* **檔案連結**：[OOA UML 圖檔](./docs/ooa_uml.png)、[OOA 文字分析](./docs/OOA_Analysis.md)
* **說明**：
  * **Force-擴充性 (OCP)**：抽換 `queryWord` 的技術手段時，能夠完全不修改既有程式碼。
  * **Force-相容性**：查詢單字的技術來自第三方套件，無法要求它實作 `queryWord`。
  * **Problem**：若場景直接依賴某一種查詢技術，每次抽換都必須修改既有的程式碼。

### 2. OOD 設計階段圖
* **檔案連結**：[OOD UML 圖檔](./docs/ood_uml.png)、[PlantUML 原始檔](./docs/ood_uml.puml)
* **說明**：圖中右側為 `core`，左側為 `ManageWords` 與 `ReviewWords`，兩者各自提供 `scenes`、`commands` 與 `factories`，並依賴 `core` 的抽象。
* **歷史紀錄**：設計過程中的舊版 OOD 圖保存在 [`docs/歷史紀錄/`](./docs/歷史紀錄/)，記錄了逐步察覺的 Forces：
  * [v1](./docs/歷史紀錄/OOD_v1.png)：已套用轉接器模式。場景與選單形成 **Force-樹狀結構**，且 **Force-結構變動性** 使其組成會持續改變，與 **Force-擴充性 (OCP)** 衝突，因此導入複合模式。
  * [v2](./docs/歷史紀錄/OOD_v2.png)：`SceneManager` 以 `if-else` 建立場景。**Force-生命週期約束**（場景必須在適當的時機建立）與 **Force-擴充性 (OCP)** 衝突，因此導入工廠方法模式。
  * [v3](./docs/歷史紀錄/OOD_v3.png)：各場景的 `handleInput()` 與 `render()` 有部分 **程式重複**，但其中又有部分行為不同，因此導入樣板方法模式。
  * [v4](./docs/歷史紀錄/OOD_v4.png)：各場景自行建立選單選項。**Force-生命週期**（同一個選項在不同場景的狀態不同，必須建立多份）與 **Force-擴充性 (OCP)**（擴充場景時不需修改 `renderMenu()`）衝突，因此改由 `SceneManager` 以 `link()` 與 `DefaultMenuOptionFactory` 提供選項，再由 `MenuBuilder` 組成選單。

### 3. 系統循序圖 (Sequence Diagram)
* **檔案連結**：[循序圖圖檔](./docs/ood_sequence_diagram.png)
* **說明**：描繪 `VocabularyLearningSystem.start()` 的主迴圈：反覆取得目前的場景、顯示畫面並處理輸入，直到使用者輸入 `/ESC`。

---

## ▶️ 執行方式

### 1. 執行程式
執行 `com.ted.app.Main`，工作目錄需為本專案資料夾 `GYM10A-vocabulary-learning-system/`，才能讀取到 `dictionary.json`（找不到時會改用程式內建的 5 個單字）。

以下為新增單字的畫面：
```text
/ Manage words / Add new words
---
Current Words: light, stand, work
Words successfully added: light, stand, work
Words not found: apple, people
---
[/B] Previous Page
[/ESC] Exit
---
Please input word's names (separated by commas) that you want to add:
```

### 2. 執行測試
```bash
mvn test
```
[`TestcaseRunnerTest`](./src/test/java/com/ted/app/TestcaseRunnerTest.java) 會逐一讀取 [`src/test/resources/testcases/`](./src/test/resources/testcases/) 中的 `.in` 檔，並將輸出與同名的 `.out` 檔比對。輸出不符時只會印出差異，`mvn test` 仍會顯示成功，因此請以下列摘要中的 `failed` 為準：
```text
Golden testcase summary: total=3, passed=3, failed=0
```
