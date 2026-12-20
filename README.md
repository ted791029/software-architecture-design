# 軟體設計模式精通之旅

> 「用一趟旅程的時間，成為硬核的 Coding 高手。」
> 透過將「無形變有形」掌握高效率的迭代式設計思路，借鏡 Christopher Alexander 的細膩視角解析設計模式。用數個月的時間，累積相當於七年的進階軟體架構設計能力，最終具備獨立分析、設計與開發實戰框架的實力。

本專案收錄了多個以物件導向設計原則與設計模式為核心的實戰練習，透過由淺入深的題目與嚴謹的架構拆解，持續鍛鍊獨立思考與高品質的程式碼重構能力。

---

## 📁 專案目錄結構

| 子專案資料夾 | 專案名稱與主題 | 核心設計模式 |
| :--- | :--- | :--- |
| [`GYM2-matchmaking-system/`](./GYM2-matchmaking-system/) | **交友配對系統** | 策略模式 (Strategy Pattern) |
| [`GYM3-card-game-framework/`](./GYM3-card-game-framework/) | **牌類遊戲框架** | 樣板方法模式 (Template Method Pattern) |
| [`GYM4A-collision-detection/`](./GYM4A-collision-detection/) | **碰撞偵測＆處理** | 責任鏈模式 (Chain of Responsibility Pattern) |
| [`GYM4-Big2/`](./GYM4-Big2/) | **大老二撲克牌遊戲 (魔王題)** | 策略模式 / 複合設計模式 (OCP) |
| [`GYM5A-youtube/`](./GYM5A-youtube/) | **YouTube 訂閱機制** | 觀察者模式 (Observer Pattern) |
| [`GYM5B-shortcut-key/`](./GYM5B-shortcut-key/) | **快捷鍵設置機制** | 指令模式 (Command Pattern) |
| [`GYM5C-map-game/`](./GYM5C-map-game/) | **二維地圖冒險遊戲** | 狀態模式 (State Pattern) |
| [`GYM5-rpg/`](./GYM5-rpg/) | **真・RPG 之對戰遊戲 (魔王題)** | 策略 / 狀態 / 觀察者 / 責任鏈 (複合設計模式) |
| [`GYM6A-friends-relationship-analyzer/`](./GYM6A-friends-relationship-analyzer/) | **好友關係分析器** | 轉接器模式 (Adapter Pattern) |
| [`GYM6B-employee-database/`](./GYM6B-employee-database/) | **【延遲載入】員工資料表存取** | 代理人模式 (Proxy Pattern) |
| [`GYM6C-logger/`](./GYM6C-logger/) | **日誌框架** | 複合模式 (Composite Pattern) |
| [`GYM6-prescriber-system/`](./GYM6-prescriber-system/) | **處方診斷系統** | 門面模式 (Facade Pattern) |
| [`GYM7-service-discovery/`](./GYM7-service-discovery/) | **服務探索/負載平衡機制** | 裝飾者模式 (Decorator Pattern) |
| [`GYM8-fsm/`](./GYM8-fsm/) | **社群機器人引擎＆有限狀態機框架 (魔王題)** | 狀態 / 複合 / 門面 / 責任鏈 (複合設計模式) |
| [`GYM9A-computation-model/`](./GYM9A-computation-model/) | **計算模型** | 單體模式 (Singleton Pattern) |
| [`GYM9B-ascii-ui-theme/`](./GYM9B-ascii-ui-theme/) | **ASCII 介面主題** | 抽象工廠模式 (Abstract Factory Pattern) |
| [`GYM9-genetic-algorithm/`](./GYM9-genetic-algorithm/) | **基因演算法套件** | 工廠方法模式 (Factory Method Pattern) |
| [`GYM10A-vocabulary-learning-system/`](./GYM10A-vocabulary-learning-system/) | **單字學習系統＆命令行程式控制反轉框架 (魔王題)** | 樣板方法 / 工廠方法 / 複合 / 指令 / 轉接器 (複合設計模式) |
| [`GYM10-web-framework/`](./GYM10-web-framework/) | **Web Framework (魔王題)** | 策略 / 轉接器 / 責任鏈 / 門面 / 樣板方法 / 代理人 (複合設計模式) |

---

## 🚀 子專案導覽

### 1. 策略模式——你的配對系統
- **子專案路徑**：`./GYM2-matchmaking-system/`
- **主題簡介**：開發一個支援多種配對策略（距離先決、興趣先決）的交友系統，並挑戰動態策略切換與無類別組合爆炸的反向策略 (Reverse Strategy)。
- **詳細說明**：請參考 [GYM2 README](./GYM2-matchmaking-system/README.md)

### 2. 樣板方法——牌類遊戲框架
- **子專案路徑**：`./GYM3-card-game-framework/`
- **主題簡介**：整合「簡易撲克牌比大小」與「簡易 UNO」兩款遊戲，利用樣板方法將共同流程與玩家/牌堆互動抽象化，將重複程式碼減至最低。
- **詳細說明**：請參考 [GYM3 README](./GYM3-card-game-framework/README.md)

### 3. 責任鏈模式——碰撞偵測＆處理
- **子專案路徑**：`./GYM4A-collision-detection/`
- **主題簡介**：開發一維世界的生命碰撞偵測與處理 DEMO 程式，支援 Hero、Water、Fire 多種生物互動與狀態變化，並嚴格遵循開閉原則（OCP），讓未來擴充新生命或碰撞效果時不需修改既有領域模型。
- **詳細說明**：請參考 [GYM4A README](./GYM4A-collision-detection/README.md)

### 4. 魔王題——大老二撲克牌遊戲 (Big-2)
- **子專案路徑**：`./GYM4-Big2/`
- **主題簡介**：高難度綜合實戰演練。完整實作大老二撲克牌遊戲的複雜規則、輸入輸出測資驗證與回合流程控制，並嚴格要求在「不同牌型的支援」上遵循開閉原則 (OCP)。
- **詳細說明**：請參考 [GYM4 README](./GYM4-Big2/README.md)

### 5. 觀察者模式——YouTube 訂閱機制
- **子專案路徑**：`./GYM5A-youtube/`
- **主題簡介**：模擬 YouTube 頻道與訂閱者的互動機制。當頻道上傳新影片時自動發送通知，並讓不同訂閱者（如水球、火球）根據影片長度條件執行按讚或解除訂閱，同時遵循開閉原則 (OCP)。
- **詳細說明**：請參考 [GYM5A README](./GYM5A-youtube/README.md)

### 6. 指令模式——快捷鍵設置機制
- **子專案路徑**：`./GYM5B-shortcut-key/`
- **主題簡介**：模擬軍用主控室的主控制器，允許將鍵盤按鍵 (`a-z`) 靈活綁定至坦克與通訊設備等裝置操作或重置功能，並透過指令模式完美支援 Undo (還原)、Redo (重做) 以及多步驟指令巨集 (Macro)。
- **詳細說明**：請參考 [GYM5B README](./GYM5B-shortcut-key/README.md)

### 7. 狀態模式——二維地圖冒險遊戲
- **子專案路徑**：`./GYM5C-map-game/`
- **主題簡介**：在隨機生成的二維地圖上，主角與怪物輪流移動、攻擊並拾取寶物（無敵星星、毒藥、加速藥水、補血罐、任意門、惡魔果實、王者之印）。角色會因寶物或受傷進入無敵、中毒、加速、恢復、混亂、蓄力、爆發、瞬身等狀態，並透過狀態模式將各狀態的行為與持續回合、狀態轉換封裝於獨立的 State 類別中，讓新增狀態時不需修改角色本身。
- **詳細說明**：請參考 [GYM5C README](./GYM5C-map-game/README.md)

### 8. 魔王題——真・RPG 之對戰遊戲
- **子專案路徑**：`./GYM5-rpg/`
- **主題簡介**：「進階行為型模式」的最終魔王題。實作兩軍輪流行動的回合制戰鬥系統，包含 10 種技能（水球、火球、自我治療、石化、下毒、召喚、自爆、鼓舞、詛咒、一拳攻擊）與多種異常狀態。綜合運用策略、樣板方法、狀態、觀察者與責任鏈模式，讓新增技能或狀態時不需修改核心戰鬥流程，並以輸入輸出測資驗證結果。
- **詳細說明**：請參考 [GYM5 README](./GYM5-rpg/README.md)

### 9. 轉接器模式——好友關係分析器
- **子專案路徑**：`./GYM6A-friends-relationship-analyzer/`
- **主題簡介**：開發一個能分析共同好友與兩人之間連結 (Connectivity) 的好友關係分析器。在完全不修改 Client 端介面、同事小華的 `SuperRelationshipAnalyzer` 與第三方套件 JGraphT 的前提下，透過轉接器模式銜接彼此不相容的介面與腳本格式，並重複利用既有能力實現 Client 的意圖。
- **詳細說明**：請參考 [GYM6A README](./GYM6A-friends-relationship-analyzer/README.md)

### 10. 代理人模式——【延遲載入】員工資料表存取
- **子專案路徑**：`./GYM6B-employee-database/`
- **主題簡介**：為可能多達上千萬筆的員工資料表設計存取工具。透過位移索引檔直接跳到指定列讀取，避免記憶體耗盡；並在不修改既有 `Database`、`Employee` 設計的前提下，以虛擬代理實現下屬的延遲載入 (Lazy Initialization)，以保護代理實現密碼保護。
- **詳細說明**：請參考 [GYM6B README](./GYM6B-employee-database/README.md)

### 11. 複合模式——日誌框架
- **子專案路徑**：`./GYM6C-logger/`
- **主題簡介**：開發一個支援父子階層的日誌框架。日誌器可以設定分級門檻、輸出器與訊息佈置，未設定的部分繼承父日誌器。以複合模式實作可巢狀組合的複合輸出器，以策略模式抽換訊息佈置，讓擴充新的輸出器或排版時都不需修改既有程式碼，並支援以 JSON 設定檔建立整棵日誌器樹。
- **詳細說明**：請參考 [GYM6C README](./GYM6C-logger/README.md)

### 12. 門面模式——處方診斷系統
- **子專案路徑**：`./GYM6-prescriber-system/`
- **主題簡介**：為醫院開發處方診斷系統的核心模組。診斷器以隊列依序處理多位用戶的診斷要求，並以責任鏈模式比對新冠肺炎、有人想你了、睡眠呼吸中止症等診斷規則，讓維護者能從外部擴充新規則。再以門面模式提供單一入口，讓用戶只需 1～3 行程式就能完成「載入資料 → 診斷 → 建立病例 → 匯出 JSON / CSV」的完整流程。
- **詳細說明**：請參考 [GYM6 README](./GYM6-prescriber-system/README.md)

### 13. 裝飾者模式——服務探索/負載平衡機制
- **子專案路徑**：`./GYM7-service-discovery/`
- **主題簡介**：開發一個支援多種機制搭配的 Http Client 套件，包含服務探索（失效的 IP 10 分鐘後恢復）、輪流式負載平衡與黑名單。以裝飾者模式將每種機制做成可層層包裝的裝飾者，讓 Client 能任意排列組合，避免類別組合爆炸，擴充新機制或新的 Http Client 實作時也不需修改既有程式碼。
- **詳細說明**：請參考 [GYM7 README](./GYM7-service-discovery/README.md)

### 14. 魔王題——社群機器人引擎＆有限狀態機框架
- **子專案路徑**：`./GYM8-fsm/`
- **主題簡介**：開發一款社群機器人，依「正常、錄音、知識王」等狀態回應聊天、貼文與廣播事件。將狀態與轉移的重複邏輯萃取成支援任意深度子狀態機的有限狀態機框架，再以門面模式包裝成社群機器人模組，形成「FSM 模組 → 機器人模組 → 應用層」三層架構，讓開發者能以簡潔的語法定義機器人行為。
- **詳細說明**：請參考 [GYM8 README](./GYM8-fsm/README.md)

### 15. 單體模式——計算模型
- **子專案路徑**：`./GYM9A-computation-model/`
- **主題簡介**：開發一個計算模型套件，將大小為 1000 的向量乘上 1000 × 1000 的矩陣來完成線性轉換，並且只需新增矩陣檔就能擴充新的模型。以單體模式確保只有一個矩陣管理者，並搭配延遲載入與雙重檢查鎖定，讓昂貴的矩陣即使在多執行緒下也只會載入一次。
- **詳細說明**：請參考 [GYM9A README](./GYM9A-computation-model/README.md)

### 16. 抽象工廠模式——ASCII 介面主題
- **子專案路徑**：`./GYM9B-ascii-ui-theme/`
- **主題簡介**：開發一個 ASCII 文字介面套件，支援按鈕、數字列表與文字三種控制項，以及基礎風與漂亮風兩種主題。以抽象工廠模式確保同一主題的控制項風格一致，並以策略模式抽換各控制項的呈現方式，只需一行程式碼就能切換主題，擴充新主題時也不需修改既有的控制項。
- **詳細說明**：請參考 [GYM9B README](./GYM9B-ascii-ui-theme/README.md)

### 17. 工廠方法模式——基因演算法套件
- **子專案路徑**：`./GYM9-genetic-algorithm/`
- **主題簡介**：開發一個基因演算法套件，將篩選、交配、變異的演化流程抽成共用的基礎，並以工廠生產排程與購物網站推薦兩個情境驗證。以工廠方法模式讓各情境決定要建立哪一種個體，搭配策略模式抽換演化的每個步驟，不需修改套件就能支援新的最佳化問題。
- **詳細說明**：請參考 [GYM9 README](./GYM9-genetic-algorithm/README.md)

### 18. 魔王題——單字學習系統＆命令行程式控制反轉框架
- **子專案路徑**：`./GYM10A-vocabulary-learning-system/`
- **主題簡介**：開發一個命令行的單字學習系統，支援查詢、新增、刪除與複習單字。將畫面顯示、場景導覽與生命週期等重複邏輯萃取成場景控制框架，以樣板方法模式固定流程、工廠方法模式建立場景、複合模式與指令模式組成選單，並以轉接器模式抽換查詢單字的技術，新增場景時不需修改既有的場景。
- **詳細說明**：請參考 [GYM10A README](./GYM10A-vocabulary-learning-system/README.md)

### 19. 魔王題——Web Framework
- **子專案路徑**：`./GYM10-web-framework/`
- **主題簡介**：從零打造一套 Web Framework，提供路由、參數綁定、序列化、異常處理與 IoC 容器，並以它實作會員系統。以策略模式管理物件的生命週期、轉接器模式隔離第三方技術、責任鏈模式處理例外與參數綁定、樣板方法模式統一 annotation 的解析流程、代理人模式處理不同生命週期的元件，並以門面模式簡化框架的使用方式，擴充功能時不需修改框架核心。
- **詳細說明**：請參考 [GYM10 README](./GYM10-web-framework/README.md)

---

## 💡 設計模式學習精神
每個專案皆嚴格遵循道館的黃金思維脈絡：
1. **OOA (物件導向分析)**：捕捉行為變動性與擴充性 Forces，釐清 Problem。
2. **OOD (物件導向設計)**：透過適當的設計模式解決 Problem，並產出清晰的 UML 類別圖與循序圖。