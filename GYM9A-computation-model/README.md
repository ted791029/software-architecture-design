# 單體模式——計算模型

## 📌 系統簡介
本專案為一個 **計算模型套件 (Computation Model)**。使用者以名稱取得模型，並傳入一個大小為 1000 的向量 (Vector)；模型會將向量乘上自己的 1000 × 1000 矩陣 (Matrix)，再回傳 **線性轉換 (Linear Transformation)** 後的新向量。

每個模型的矩陣都有一百萬個浮點數，載入時會耗費大量的時間與記憶體。若有多個執行緒同時使用模型，就可能重複載入同一個矩陣。本專案以 **單體模式 (Singleton Pattern)** 確保整個程式只有一個矩陣管理者，並搭配 **延遲載入 (Lazy Loading)** 與 **雙重檢查鎖定 (Double-Checked Locking)**，讓每個矩陣只在第一次使用時載入一次。

---

## 🛠️ 核心規則與系統功能

### 1. 模型
題目定義了三種模型，計算流程都相同，差別只在於使用的矩陣。每個模型的矩陣存放在 `<模型名稱>.mat` 檔案中：

| 模型 | 矩陣檔 | 本專案是否附上 |
| :--- | :--- | :---: |
| **Reflection** | [`Reflection.mat`](./src/main/resources/Reflection.mat)（對角線為 `-1`，使向量的每個元素變號） | ✅ |
| **Scaling** | `Scaling.mat` | - |
| **Shrinking** | `Shrinking.mat` | - |

將矩陣檔放進 `src/main/resources/`，就能以檔名（含副檔名，例如 `createModel("Reflection.mat")`）建立對應的模型。

### 2. 線性轉換
- **輸入**：大小為 1000 的浮點數向量 `v`。
- **輸出**：大小同樣為 1000 的新向量 `r = v × m`，其中 `r[j] = Σ v[i] × m[i][j]`，也就是向量與矩陣第 `j` 欄逐元素相乘後加總。
- **範例**（將大小簡化為 2）：`v = (1, 2)`、`m = [[1, 2], [3, 4]]`，則 `r = (1×1 + 2×3, 1×2 + 2×4) = (7, 10)`。
- 向量為 `null`，或向量長度與矩陣列數不同時，會拋出例外。

### 3. 矩陣檔格式 (`.mat`)
每一行代表矩陣的一列，數值之間以空白隔開，共 1000 行、每行 1000 個數值：
```text
-1 0 0 0 ...
0 -1 0 0 ...
0 0 -1 0 ...
```

---

## 🎯 設計需求（非功能性需求）

題目的設計需求分成三個版本，逐步疊加：

| 版本 | 設計需求 | 說明 |
| :---: | :--- | :--- |
| v1 | **模型擴充性 (OCP)** | 擴充或刪除模型時，只需新增或移除矩陣檔，完全不修改既有程式碼；因此不能為每種模型各開一個類別。 |
| v1 | **節省記憶體** | `createModel()` 每次都回傳新的模型物件，但模型的二維浮點數陣列不能被重複創建，並要防範 Client 以無節制的操作過度消耗記憶體。 |
| v2 | **延遲載入 (Lazy Loading)** | 直到真正要用到資料時，才將矩陣載入記憶體。 |
| v3 | **支援併發存取** | 多位 Client 同時使用 `Models` 與 `Model` 時，依然保證 v1 與 v2 的要求。 |

---

## 🧩 設計架構

### 1. 類別職責
| 類別 | 職責 |
| :--- | :--- |
| `Models` / `ModelsCreator` | 套件的入口，以 `createModel(name)` 建立模型 |
| `Model` / `ModelEntity` | 執行線性轉換；第一次計算時才向 `MatrixManager` 取得矩陣 |
| `MatrixManager` | **單體 (Singleton)**，負責載入矩陣檔，並以名稱快取 |
| `Matrix` | 保存矩陣資料 |

使用者只依賴 `Models` 與 `Model` 兩個介面，不需要知道矩陣如何載入與共用。

### 2. 如何做到模型擴充的 OCP
三種模型共用同一個 `ModelEntity`，以 `name` 決定要載入哪一份矩陣檔，程式中沒有任何模型專屬的類別或 `if-else`。因此新增模型時，只需要新增矩陣檔。

### 3. 如何確保矩陣只載入一次
1. **唯一的管理者**：`MatrixManager` 的建構子為 `private`，只能透過 `MatrixManager.INSTANCE` 取得。實例在類別載入時建立，由 JVM 保證只會建立一次。此時還沒有載入任何矩陣，所以不會占用大量記憶體。
2. **以名稱快取**：`MatrixManager` 以 `Map<String, Matrix>` 保存已載入的矩陣，所有模型共用同一份資料。
3. **雙重檢查鎖定**：`getMatrix(name)` 先檢查快取，沒有資料時才以 `ReentrantLock` 上鎖，取得鎖之後再檢查一次，避免等待中的執行緒重複載入。

---

## 📊 OOA / OOD 設計與 UML 架構

### 1. OOA 分析階段圖
* **檔案連結**：[OOA UML 圖檔](./docs/ooa_uml.png)
* **說明**：
  * `Models` 負責建立 `Model`，`ModelEntity` 從 `<模型名稱>.mat` 讀取矩陣後執行線性轉換。
  * **Force-避免重複創建**：避免模型的浮點數二維陣列被重複創建出來。
  * **Problem**：若由每個 `ModelEntity` 自行讀取矩陣檔，每建立一個模型就會多出一份相同的矩陣，浪費大量的時間與記憶體。

### 2. OOD 設計階段圖
* **檔案連結**：[OOD UML 圖檔](./docs/ood_uml.png)
* **說明**：
  * 將讀取與保存矩陣的職責抽到 `MatrixManager`，以名稱對應 `Matrix`。
  * 導入 **Singleton Pattern**：`MatrixManager` 以靜態的 `INSTANCE` 保存唯一的實例，並將建構子設為 `private`。
  * `ModelEntity` 在 `linearTransformation()` 中發現 `matrix` 為 `null` 時，才向 `MatrixManager` 取得矩陣。
* **歷史紀錄**：設計過程中的舊版 OOD 圖保存在 [`docs/歷史紀錄/`](./docs/歷史紀錄/)，記錄了逐步察覺的 Forces：
  * [v1](./docs/歷史紀錄/OOD_v1.png)：建立物件時就已經載入矩陣，與「希望套件能夠盡量延遲載入」互相衝突。
  * [v2](./docs/歷史紀錄/OOD_v2.png)：多位 Client 併發依賴 `MatrixManager`，可能創建出多個實例；但創建的資源昂貴，必須確定只創建一次，因此導入單體模式。

### 3. 系統循序圖 (Sequence Diagram)
* **檔案連結**：[循序圖圖檔](./docs/ood_sequence_diagram.png)
* **說明**：描繪使用者先呼叫 `ModelsCreator.createModel()` 取得模型，再呼叫 `ModelEntity.linearTransformation()` 取得轉換後的向量。

---

## ▶️ 執行方式

`Main` 以 10 個執行緒執行 100 個任務，每個任務都各自建立模型並執行一次線性轉換：
```java
Models models = new ModelsCreator();
Model model = models.createModel("Reflection.mat");
model.linearTransformation(vector);
```

輸出範例（任務的完成順序每次不同）：
```text
進入耗費大量資源
Task 0 done by pool-1-thread-1
Task 7 done by pool-1-thread-8
...
Task 99 done by pool-1-thread-2
All threads finished.
```

- `進入耗費大量資源` 代表載入了一次矩陣檔。即使有 100 個任務，這行也只會出現一次。
- 程式以相對路徑 `src/main/resources/` 讀取矩陣檔，因此執行時的工作目錄需為本專案資料夾 `GYM9A-computation-model/`。若只印出 `All threads finished.` 而沒有任何 `Task` 訊息，通常就是工作目錄不正確。
