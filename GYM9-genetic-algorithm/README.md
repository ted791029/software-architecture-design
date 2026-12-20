# 工廠方法模式——基因演算法套件

## 📌 系統簡介
本專案為一個 **基因演算法套件 (Genetic Algorithm)**。電商公司的各個產品團隊都在撰寫大同小異的「最佳化演算法」，本套件將演化流程抽成共用的基礎，讓各團隊只需描述自己的問題，就能得到客製化的基因演算法。

本專案透過 **工廠方法模式 (Factory Method Pattern)**，將「建立哪一種個體」延遲到各個應用情境決定，使套件在交配時能不斷產生後代，卻不需要知道個體的實際類別；並搭配 **策略模式 (Strategy Pattern)** 抽換篩選、交配、變異與終止條件，以及 **樣板方法模式 (Template Method Pattern)** 讓各情境只需實作自己的目標函數。

專案中以「工廠生產排程」與「購物網站推薦」兩個情境，驗證套件的易用性。

---

## 🛠️ 核心規則與系統功能

### 1. 領域知識
| 名詞 | 說明 | 對應類別 |
| :--- | :--- | :--- |
| **種群 (Population)** | 一群個體 | `Population` |
| **個體 (Individual)** | 最佳化問題的一個「答案」 | `Individual` |
| **染色體 (Chromosome)** | 個體身上的一序列基因 | `List<Genes>` |
| **基因 (Genes)** | 組成答案的基礎元素 | `Genes` |
| **適應度 (Fitness)** | 答案好壞的量化指標，越大越好 | `Individual.fitness()` |

### 2. 演化流程
每次迭代依序執行以下步驟，直到終止條件成立或達到最大迭代次數，最後回傳種群中適應度最好的個體：
1. **篩選 (Selection)**：優勝劣汰，選出一群個體作為父母。
2. **交配 (Crossover)**：父母兩兩配對，產生遺傳雙方基因的後代。
3. **變異 (Mutation)**：後代依變異機率改變基因，增加多樣性。

### 3. 套件內建的策略
| 步驟 | 策略 | 說明 |
| :--- | :--- | :--- |
| **篩選** | `Tournament` | 隨機取出數個個體（預設 2 個）比較，留下適應度最好的 |
| | `Rank` | 依適應度排序，排名越好，被選中的機率越高 |
| **交配** | `SinglePoint` | 隨機選擇一個交配點，交換該點之後的基因 |
| | `TwoPoint` | 隨機選擇兩個交配點，交換兩點之間的基因 |
| | `Uniform` | 每個基因各有一半的機率來自父或母，父母的染色體長度須相同 |
| **變異** | `RandomReplacement` | 隨機挑選數個基因（預設 2 個），替換成基因池中的基因 |
| | `Inversion` | 將染色體中一段連續的基因反轉 |

終止條件 `TerminationConditionStrategy` 由使用者自行提供，例如 `() -> false` 代表只以最大迭代次數為準。

### 4. 應用情境
| 項目 | 工廠生產排程 | 購物網站推薦 |
| :--- | :--- | :--- |
| **個體** | `FactorySchedule`（產品的生產順序） | `Recommendation`（推薦清單） |
| **基因** | `Product`（一件待生產的產品） | `Product`（一件推薦的商品） |
| **目標** | 最小化完工時間 | 最大化客戶的喜好度總和 |
| **條件** | 2 台機器、4 名工人；A × 100（2 小時）、B × 200（4 小時）、C × 300（6 小時） | 預算 700 元、承重 15 公斤；類別 A 80%、B 60%、C 20% |
| **懲罰** | 產量每差一件加 1000 | 依總價、總重量偏離上限的比例扣分 |
| **使用的策略** | `Tournament(3)`、`Uniform`、`Inversion` | `Rank`、`SinglePoint`、`Inversion` |
| **種群／迭代／變異率** | 30／100／0.1 | 50／100／0.15 |

- **工廠生產排程**：依染色體的順序，將產品逐一指派給最早有空的機器。工人數多於機器數，不會成為瓶頸，因此計算時只考慮機器。
- **購物網站推薦**：預算與承重以扣分的方式納入目標函數，並非硬性限制，因此**推薦結果可能超出預算或承重**。

---

## 🎯 設計需求（非功能性需求）

- **減少重複程式碼**：兩個情境共用同一份演算法，不需要各自設計演算法，以最少的程式碼完成。
- **擴充性 (OCP)**：不需修改套件的程式碼，就能支援新的最佳化問題。
- **可讀性 (Readability)**：套件的程式碼要能展現種群、個體、基因、篩選、交配、變異等領域知識，讀起來就像在展示優勝劣汰的過程。

---

## 🧩 設計架構

### 1. 工廠方法模式的角色
| 角色 | 對應類別 |
| :--- | :--- |
| **Creator** | `IndividualFactory`，宣告工廠方法 `create(chromosome)` |
| **Concrete Creator** | `FactoryScheduleFactory`、`RecommendationFactory` |
| **Product** | `Individual` |
| **Concrete Product** | `FactorySchedule`、`Recommendation` |
| **Client** | `GeneticAlgorithm` 與各個 `CrossoverStrategy`，只依賴 `IndividualFactory` 與 `Individual` |

各情境計算目標函數所需的資料（例如 `Factory`、`Customer`）由具體工廠持有，並在建立個體時傳入，套件不需要知道它們的存在。

### 2. 搭配的模式
- **策略模式**：`SelectionStrategy`、`CrossoverStrategy`、`MutationStrategy`、`TerminationConditionStrategy` 皆可由使用者抽換或自行實作。
- **樣板方法模式**：`Individual.fitness()` 呼叫抽象方法 `objectiveFunction()` 取得目標值，再依 `FitnessType` 換算成適應度：`MAX_VALUE` 直接回傳，`MIN_VALUE` 則取負值。如此一來，無論是最大化或最小化的問題，套件都只需要尋找適應度最大的個體。

### 3. Package 劃分
| Package | 內容 |
| :--- | :--- |
| `geneticAlgorithm` | 套件核心與各策略介面 |
| `geneticAlgorithm.selectionStrategy`、`crossoverStrategy`、`mutationStrategy` | 套件內建的策略 |
| `factoryProductionScheduling` | 情境一：工廠生產排程 |
| `shoppingRecommendation` | 情境二：購物網站推薦 |

兩個情境都依賴套件，套件則不依賴任何情境。

### 4. 如何支援新的最佳化問題
1. 讓組成答案的元素繼承 `Genes`。
2. 繼承 `Individual`，在 `objectiveFunction()` 中計算目標值。
3. 實作 `IndividualFactory`，建立上述的個體，並指定 `FitnessType`。
4. 準備初始種群，選擇策略後建立 `GeneticAlgorithm` 並呼叫 `run()`。

---

## 📊 OOA / OOD 設計與 UML 架構

### 1. OOA 分析階段圖
* **檔案連結**：[OOA UML 圖檔](./docs/ooa_uml.png)
* **說明**：
  * **Force-BV（原始型）**：`selection`、`crossover`、`mutation` 與 `terminationCondition` 都需要可抽換多種行為，並允許使用者客製化。
  * **Force-擴充性 (OCP)**：擴充新的行為或新的最佳化問題時，不必修改既有的套件程式碼。
  * **Force**：不同情境下的 `Individual` 代表不同的物件，計算適應度的方式也不同，而 `GeneticAlgorithm` 不知道實際的應用情境。
  * **Problem**：若在套件中以 `if-else` 判斷各種行為與情境，每新增一種都必須修改套件。

### 2. OOD 設計階段圖
* **檔案連結**：[OOD UML 圖檔](./docs/ood_uml.png)
* **說明**：
  * 導入 **Strategy Pattern**：將篩選、交配、變異與終止條件抽成各自的介面。
  * 導入 **Template Method Pattern**：由 `Individual` 的子類別實作 `objectiveFunction()`。
  * 導入 **Factory Method Pattern**：以 `IndividualFactory` 建立後代，由各情境提供具體工廠。
* **歷史紀錄**：設計過程中的舊版 OOD 圖保存在 [`docs/歷史紀錄/`](./docs/歷史紀錄/)：
  * [v1](./docs/歷史紀錄/OOD_v1.png)：套用策略模式與樣板方法模式後，`CrossoverStrategy` 仍須自行建立個體。**Force-生命週期約束性**（交配時必須一直重複建立 `Individual` 的實作類別）與 **Force-擴充性 (OCP)**（擴充 `Individual` 的種類時不需修改既有程式碼）互相衝突，因此進一步導入工廠方法模式。

### 3. 系統循序圖 (Sequence Diagram)
* **檔案連結**：[循序圖圖檔](./docs/ood_sequence_diagram.png)
* **說明**：描繪呼叫 `GeneticAlgorithm.run()` 後，依序進行篩選、交配、變異，最後透過 `fitness()` 與 `objectiveFunction()` 找出最佳個體的過程。

---

## ▶️ 執行方式

兩個情境各有一個 `Main`，可分別執行。基因演算法採用隨機的方式演化，每次執行的結果可能不同。

### 1. 工廠生產排程
執行 `com.ted.app.factoryProductionScheduling.Main`：
```text
=== Factory production scheduling (GA) ===
Objective value (lower is better): 1400.0
Fitness: -1400.0
--- Machine workloads (hours) ---
Machine 1: 1400
Machine 2: 1400
--- Produced quantities ---
Product A: 100 / required 100
Product B: 200 / required 200
Product C: 300 / required 300
```
所有產品的總工時為 2800 小時，由 2 台機器平均分攤，因此 1400 小時即為理論上的最短完工時間。

### 2. 購物網站推薦
執行 `com.ted.app.shoppingRecommendation.Main`，以下為其中一次符合預算與承重的結果：
```text
=== 購物網站推薦 (GA) ===
目標值（喜好度總和，越大越好）: 2.991836734693878
Fitness: 2.991836734693878
總花費: 680 元（預算 700）
總重量: 15 公斤（上限 15）
--- 推薦清單 ---
    名稱 2, 價格 200 元, 重量 3 kg, 類別 A x 1
    名稱 5, 價格 180 元, 重量 6 kg, 類別 C x 1
    名稱 1, 價格 100 元, 重量 2 kg, 類別 A x 3
```
