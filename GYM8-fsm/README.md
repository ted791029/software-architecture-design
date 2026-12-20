# 魔王題——社群機器人引擎＆有限狀態機框架

## 📌 系統簡介
本專案為 **社群機器人引擎**：在 Waterball 社群中，機器人會依照自己當下的「狀態」回應聊天訊息、在貼文底下留言、錄下廣播內容，或主持一場知識王問答遊戲，成員也能透過標記機器人來下達指令。

若直接以 `if-else` 實作，程式會不斷重複「在某個狀態下發生某個事件，若符合某個條件，就執行某些行為並切換狀態」的邏輯。因此本專案的重點是把這段邏輯萃取成可重複使用的 **有限狀態機 (Finite-state Machine, FSM) 框架**，並分成三層：

1. **FSM 模組**：通用的有限狀態機，支援任何深度的子狀態機，完全不知道「機器人」的存在。
2. **社群機器人模組**：以門面模式包裝 FSM 模組，提供更簡潔的語法來定義機器人。
3. **應用層**：使用社群機器人模組，實作 Waterball 社群與機器人。

---

## 🛠️ 核心規則與系統功能

### 1. Waterball 社群
成員登入後才能在各頻道活動，並分為 **管理員 (Admin)** 與 **一般成員 (Member)** 兩種權限。

| 頻道 | 說明 |
| :--- | :--- |
| **聊天室 (Chat Room)** | 發送訊息，可標記零到多位成員。對機器人下達指令的方式，就是發送標記 `bot` 的訊息。 |
| **論壇 (Forum)** | 發布貼文，機器人會在貼文底下留言。 |
| **廣播 (Broadcast)** | 開始廣播後才能傳遞語音訊息，同一時間最多只有一位成員廣播。 |

### 2. 機器人的狀態
機器人有三個主要狀態，每個主要狀態底下又各有兩個子狀態：

| 主要狀態 | 子狀態 | 行為 |
| :--- | :--- | :--- |
| **正常 (Normal)** | 預設對話 (Default Conversation) | 依序輪播回覆 `good to hear`、`thank you`、`How are you`；在貼文底下留言 `Nice post` 並標記發文者 |
| | 互動 (Interacting) | 依序輪播回覆 `Hi hi😁`、`I like your idea!`；在貼文底下留言 `How do you guys think about it?` 並標記所有線上成員 |
| **錄音 (Record)** | 等待 (Waiting) | 等待成員開始廣播 |
| | 錄音中 (Recording) | 記錄每一筆語音訊息，離開此狀態時輸出 Record Replay 並標記錄音者 |
| **知識王 (Knowledge King)** | 出題 (Questioning) | 共 3 題，每題第一位標記機器人並答對的成員得 1 分；答錯時不回應 |
| | 感謝參與 (Thanks For Joining) | 公布遊戲結果。若沒有人正在廣播就以廣播公布，否則以聊天訊息公布 |

### 3. 狀態轉移
| 從 | 事件 | 條件 | 到 |
| :--- | :--- | :--- | :--- |
| 預設對話 | 成員登入 | 線上人數（含機器人）≥ 10 | 互動 |
| 互動 | 成員登出 | 線上人數（含機器人）< 10 | 預設對話 |
| 正常 | 新訊息 | `record` 指令 | 錄音（已有人廣播時進入「錄音中」，否則進入「等待」） |
| 等待 | 開始廣播 | - | 錄音中 |
| 錄音中 | 停止廣播 | - | 等待 |
| 錄音 | 新訊息 | `stop-recording` 指令 | 正常 |
| 正常 | 新訊息 | `king` 指令 | 知識王（出題） |
| 出題 | 新訊息／出題時間結束 | 3 題全部答完，或已超過 1 小時 | 感謝參與 |
| 感謝參與 | 新訊息 | `play again` 指令 | 出題 |
| 知識王 | 新訊息 | `king-stop` 指令 | 正常 |
| 知識王 | 感謝參與時間結束 | 進入感謝參與後經過 20 秒 | 正常 |

### 4. 指令
| 指令 | 額度 | 權限 | 可使用的狀態 |
| :--- | :---: | :--- | :--- |
| `king` | 5 | 管理員 | 正常 |
| `king-stop` | 0 | 管理員 | 知識王 |
| `play again` | 5 | 任何成員 | 感謝參與 |
| `record` | 3 | 任何成員 | 正常 |
| `stop-recording` | 0 | 下達 `record` 的錄音者 | 錄音 |

- 額度 (Quota) 由全社群成員共用。
- 權限或額度不足時，指令會靜默失敗，不會輸出錯誤訊息。
- 指令本身也是一則聊天訊息，所以機器人會先依當前狀態處理該訊息，再執行指令。例如在預設對話狀態下收到 `king @bot`，會先回覆輪播訊息，再進入知識王狀態。

---

## 🎯 設計需求（非功能性需求）

- **FSM 模組獨立性**：FSM 模組只負責有限狀態機的運作，不依賴社群機器人的任何概念。
- **FSM 模組擴充性 (OCP)**：調整轉移邏輯、擴充新的狀態，或擴充新的 Trigger、Guard、Action 時，無需修改 FSM 模組的既有程式碼。
- **子狀態機**：一個狀態本身也可以是一台有限狀態機，並支援任何深度。
- **開發者的生產力**：開發者能以最少且最有可讀性的程式開發新的機器人，修改既有機器人時也不必留意過多細節。

---

## 🧩 設計架構

### 1. 三層架構
| 層級 | Package | 主要類別 |
| :--- | :--- | :--- |
| **應用層** | `com.ted.app` | `waterballCommunity`（社群、頻道、事件管理）、`waterballCommunityBot`（機器人的狀態、Guard、Action 與設定） |
| **社群機器人模組** | `com.ted.bot` | `BotFSMFacade`、`BotFSMConfigurer`、`BotLeafState`、`BotComponentState`、`BotAction`、`BotGuard`、`BotEvent` |
| **FSM 模組** | `com.ted.fsm` | `FiniteStateMachine`、`Transition`、`Trigger`、`Guard`、`Action`、`LeafState`、`ComponentState` |

依賴方向只會由上往下：應用層 → 社群機器人模組 → FSM 模組。

### 2. Force 與對應的設計
| Force | 採用的設計 | 對應類別 |
| :--- | :--- | :--- |
| 機器人在不同狀態下，對同一個事件有不同的反應 | **狀態模式 (State)** | `AbstractState.response()`，由 `DefaultConversation`、`Recording`、`Questioning` 等狀態各自實作 |
| 「狀態」與「轉移」的交互邏輯不斷重複 | **萃取成框架** | `FiniteStateMachine` 統一處理轉移流程，`Transition` 以資料的形式描述轉移規則 |
| 狀態底下還有子狀態，且深度不限 | **複合模式 (Composite)** | `LeafState` 為葉節點；`ComponentState` 既是狀態，也是一台 `FiniteStateMachine` |
| 每條轉移的條件與行為各不相同，且會持續新增 | **策略模式 (Strategy)** | `Guard`、`Action` 介面，由應用層的 `guards`、`actions` 實作 |
| FSM 模組的類別多，學習成本高 | **門面模式 (Facade)** ＋ **流暢介面 (Fluent Interface)** | `BotFSMFacade` 為唯一入口，開發者只需實作 `BotFSMConfigurer` 的兩個 `configure()` |
| 事件、機器人回應與輸出格式的種類多，且會持續新增 | **責任鏈模式 (Chain of Responsibility)** | `StateResponseHandler`（狀態如何回應事件）、`BotResponseHandler`（將機器人的回應轉成事件）、`PrintHandler`（輸出格式） |
| 社群與機器人需要互相溝通，但不應直接依賴對方的實作 | **依賴反轉 (DIP)** | 社群透過 `CommunityBot` 介面呼叫機器人，機器人透過 `Community` 介面查詢社群 |

### 3. FSM 處理事件的流程
`FiniteStateMachine.sendEvent(event)` 的流程固定為：
1. 若當前狀態是 `ComponentState`，先把事件交給子狀態機處理（逐層往下）。
2. 呼叫當前狀態的 `response()`。
3. 尋找符合「來源狀態、事件、Guard」的第一條轉移。找到時，依序執行來源狀態的 Exit Action、轉移本身的 Action、目標狀態的 Entry Action。若狀態含有子狀態機，會一併執行各層當前子狀態的 Action。

### 4. 如何定義一個機器人
應用層的 `BotConfigurerAdapter` 實作 `BotFSMConfigurer`，分成兩步：

**(1) 宣告狀態**，並指定該狀態的 Entry / Exit Action：
```java
states
    .componentState(Normal::new, BotStatus.NORMAL)
    .leafState(
        (enter, exit) -> new DefaultConversation(enter, exit, handler),
        new DefaultConversationEntryAction(),
        BotStatus.DEFAULT_CONVERSATION
    );
```

**(2) 宣告轉移規則**，以 `child()` 進入子狀態機、`childEnd()` 結束：
```java
fsm
    .child(BotStatus.NORMAL)
    .initial(BotStatus.DEFAULT_CONVERSATION)
    .withTransition()
        .event(new BotEvent<>(BotEventName.LOGIN))
        .form(BotStatus.DEFAULT_CONVERSATION)
        .guard(new DefaultConversationMemberMaxLimit(community))
        .to(BotStatus.INTERACTING)
    .and()
    .childEnd();
```

---

## 📊 OOA / OOD 設計與 UML 架構

魔王題著重於自主發掘 Forces 與獨立設計，相關設計圖檔如下：

### 1. OOA 分析階段圖
* **檔案連結**：[OOA UML 圖檔](./docs/ooa_uml.png)
* **說明**：
  * 由 `User`、`Chanel`（`ChatRoom`、`Forum`、`Broadcast`）產生 `Event` 並放入 `EventManager`，再由子執行緒依序取出，交給 `Bot.response()` 處理。
  * `Bot` 以字串 `state` 記錄狀態，並對照圖中的狀態表決定行為。
  * **Force-有限狀態機**：以有限狀態機表示機器人的狀態。
  * **Force-重複邏輯**：「狀態 (State)」和「轉移 (Transition)」這兩者元素交互的邏輯不斷重複。
  * **Problem**：若讓 `Bot` 依字串判斷狀態與事件，每多一個狀態、指令或轉移規則，都必須回頭在 `Bot` 中增加巢狀的 `if-else` 分支。

### 2. OOD 設計階段圖
* **檔案連結**：[OOD UML 圖檔](./docs/ood_uml.png)
* **說明**：圖中由上而下即為三層架構：
  * **Application Layer**：左側為 `Community`（頻道、`EventManager`、`botResponses`、`prints`），右側為 `Bot`（`states`、`stateResponseHandlers`、`actions`、`guards`），兩者主要透過 `CommunityBot` 與 `Community` 介面溝通；程式中 `Questioning`、`ThanksForJoining` 的計時結束事件，則是直接送進 `EventManager`。
  * **社群機器人模組**：`BotFSMFacade` 搭配 `StatesConfigurer`、`FiniteStateMachineConfigurer`、`TransitionConfigurer`，把設定轉換成 FSM 模組的物件。
  * **Fsm**：`FiniteStateMachine` 持有各狀態的 `Transition`，`Transition` 再由 `Trigger`、`Guard`、`Action` 組成；`ComponentState` 同時是狀態與有限狀態機，形成可遞迴的子狀態機。
* **歷史紀錄**：設計過程中的舊版圖保存在 [`docs/歷史紀錄/`](./docs/歷史紀錄/)（[OOA v1](./docs/歷史紀錄/OOA_v1.png)，以及 OOD [v1](./docs/歷史紀錄/OOD_v1.png)、[v2](./docs/歷史紀錄/OOD_v2.png)、[v3](./docs/歷史紀錄/OOD_v3.png)、[v4](./docs/歷史紀錄/OOD_v4.png)、[v5](./docs/歷史紀錄/OOD_v5.png)、[v6](./docs/歷史紀錄/OOD_v6.png)、[v7](./docs/歷史紀錄/OOD_v7.png)、[v8](./docs/歷史紀錄/OOD_v8.png)）。

### 3. 系統循序圖 (Sequence Diagram)
* **檔案連結**：[循序圖圖檔](./docs/ood_sequence_diagram.png)
* **說明**：
  * 描繪成員登入後，依序發送訊息、發布貼文、開始廣播、傳遞語音訊息，最後登出的過程。
  * 各頻道不直接呼叫機器人，而是把事件交給 `EventManager`，再由 `EventManager` 轉交給 `Bot`。
  * 圖中沿用 OOA 階段的方法名稱：`add()`、`response()` 在程式中分別為 `submit()`、`sendEvent()`。

---

## 📥 / 📤 輸入與輸出

每一行輸入代表一個事件，格式為 `[事件名稱] {JSON 內容}`：
```text
[started] {"time": "2023-08-07 00:00:00", "quota": 20}
[login] {"memberId": "admin", "isAdmin": true}
[new message] {"authorId": "admin", "content": "king", "tags": ["bot"]}
[end]
```

對應的輸出：
```text
💬 admin: king @bot
🤖: good to hear @admin
🤖: KnowledgeKing is started!
🤖: 0. 請問哪個 SQL 語句用於選擇所有的行？
A) SELECT *
B) SELECT ALL
C) SELECT ROWS
D) SELECT DATA
```

| 事件 | JSON 欄位 |
| :--- | :--- |
| `[started]` | `time`、`quota` |
| `[login]` | `memberId`、`isAdmin` |
| `[logout]` | `memberId` |
| `[<n> <time-unit> elapsed]` | 無，用來模擬時間流逝，單位為 `seconds`、`minutes`、`hours` |
| `[new message]` | `authorId`、`content`、`tags` |
| `[new post]` | `id`、`authorId`、`title`、`content`、`tags` |
| `[go broadcasting]`、`[stop broadcasting]` | `speakerId` |
| `[speak]` | `speakerId`、`content` |
| `[end]` | 無 |

---

## ▶️ 執行方式

本專案以測試案例驗證，執行入口為 [`TestCaseRunner`](./src/test/java/com/ted/TestCaseRunner.java) 的 `main()`（`Main` 目前沒有內容）：

1. 以 IDE 執行 `TestCaseRunner.main()`，工作目錄需為本專案資料夾 `GYM8-fsm/`。
2. 程式會逐一讀取 [`src/test/resources/testcases/`](./src/test/resources/testcases/) 中的 `.in` 檔，並將輸出與同名的 `.out` 檔比對。
3. 全部執行完約需 2～3 分鐘，最後會印出通過與失敗的數量。

`TestCaseRunner` 不是 JUnit 測試，所以 `mvn test` 不會執行這些案例。要新增測試案例時，只要在 `testcases/` 中加入一組 `.in` 與 `.out` 檔即可。
