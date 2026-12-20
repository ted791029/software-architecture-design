# 抽象工廠模式——ASCII 介面主題

## 📌 系統簡介
本專案為一個 **ASCII 文字介面套件 (ASCII UI)**。開發者可以在畫面上擺放按鈕、數字列表與文字，套件會將它們繪製成由 ASCII 文字組成的字串，作為命令行程式的 UI。

本專案透過 **抽象工廠模式 (Abstract Factory Pattern)**，把「同一種主題風格的所有控制項呈現方式」交由同一個工廠建立，確保畫面風格一致；並搭配 **策略模式 (Strategy Pattern)** 抽換每種控制項的呈現方式。這樣一來，只要修改一行程式碼就能切換主題，擴充新的主題時也不需要修改控制項的程式碼。

---

## 🛠️ 核心規則與系統功能

### 1. UI 畫面
- 建立畫面時須指定高 (Height) 與寬 (Width)。
- 無論使用哪一種主題，畫面的四邊皆以 `.` 呈現。
- 座標從左上角 `(0, 0)` 開始，`x` 往右、`y` 往下；超出畫面範圍的部分不會繪製。

### 2. UI 控制項
| 控制項 | 所需參數 |
| :--- | :--- |
| **按鈕 (Button)** | 座標、內文 (text)、內距 (padding，包含寬與高) |
| **數字列表 (Numbered List)** | 座標、每一列的內文 (lines of texts) |
| **文字 (Text)** | 座標、內文 (text)，可包含多行 |

內距為按鈕的四邊與內文之間相隔的空格數。例如內距的寬為 3、高為 1 時：
```text
+-------------+
|             |
|   Example   |
|             |
+-------------+
```

### 3. 主題風格 (Theme)
| 控制項 | 基礎風 (Basic ASCII Theme) | 漂亮風 (Pretty ASCII Theme) |
| :--- | :--- | :--- |
| **按鈕** | 四角為 `+`，橫邊為 `-`，直邊為 <code>&#124;</code> | 四角為 `┌`、`┐`、`└`、`┘`，橫邊為 `─`，直邊為 `│` |
| **數字列表** | 阿拉伯數字，例如 `1. Apple` | 羅馬數字，例如 `I. Apple` |
| **文字** | 直接呈現原始內文 | 全部轉成大寫 |

---

## 🎯 設計需求（非功能性需求）

- **控制項擴充性 (OCP)**：擴充新的「按鈕」或「文字」種類時，無需修改既有程式碼。
- **主題擴充性 (OCP)**：擴充新的主題風格時，無需修改既有的套件程式碼，而是作為套件的額外插件，供開發者按需使用。
- **一行切換主題**：只需改變一行程式碼，就能改變整個 UI 的主題風格。

---

## 🧩 設計架構

### 1. 抽象工廠模式的角色
| 角色 | 對應類別 |
| :--- | :--- |
| **Abstract Factory** | `AbstractThemeWidgetFactory`，宣告 `createButton()`、`createNumberList()`、`createText()` |
| **Concrete Factory** | `BasicASCIIThemeFactory`、`PrettyASCIIThemeFactory` |
| **Abstract Product** | `ButtonThemeStrategy`、`NumberListThemeStrategy`、`TextThemeStrategy` |
| **Concrete Product** | `ButtonBasicASCIITheme`、`ButtonPrettyASCIITheme` 等，每種主題各三個 |
| **Client** | `ASCIIUI`、`Theme` 與各控制項，只依賴抽象工廠與抽象產品 |

### 2. Package 劃分
| Package | 內容 |
| :--- | :--- |
| `UICore` | 套件核心：畫面 `ASCIIUI`、控制項 `Widget` 與其子類別、抽象工廠與各個 Strategy 介面 |
| `basicASCIITheme` | 基礎風的工廠與呈現方式，也是 `ASCIIUI` 的預設主題 |
| `prettyASCIITheme` | 漂亮風的工廠與呈現方式 |

### 3. 控制項與主題的分工
- **控制項**（`Button`、`NumberedList`、`Text`）繼承 `Widget`，只保存座標、內文等資料，並將 `display()` 委派給各自的 Strategy。
- **Strategy** 決定如何將控制項轉成多行文字。
- **`ASCIIUI`** 負責畫布與邊框，將每個控制項的文字繪製到對應的座標。

### 4. 切換主題的流程
呼叫 `ASCIIUI.setAsciiTheme(factory)` 後：
1. 以新的工廠建立 `Theme`。
2. 對所有已擺放的 `Widget` 呼叫 `applyTheme(theme)`，各控制項再從 `Theme` 取得自己需要的 Strategy。

### 5. 如何擴充新的主題
1. 分別實作 `ButtonThemeStrategy`、`NumberListThemeStrategy`、`TextThemeStrategy`。
2. 實作 `AbstractThemeWidgetFactory`，回傳上述三個類別。
3. 將新的工廠傳入 `setAsciiTheme()`。

---

## 📊 OOA / OOD 設計與 UML 架構

### 1. OOA 分析階段圖
* **檔案連結**：[OOA UML 圖檔](./docs/ooa_uml.png)
* **說明**：
  * **Force-BV（原始型）**：`display` 需要可抽換多種行為，好比 `BasicASCIITheme`、`PrettyASCIITheme` 的行為並不相同，並且未來會持續增加。
  * **Force-擴充性 (OCP)**：擴充新的行為時，不必修改既有的程式。
  * **Problem**：若在每個控制項的 `display()` 中以 `if-else` 判斷主題，每新增一種主題，就必須修改所有的控制項。

### 2. OOD 設計階段圖
* **檔案連結**：[OOD UML 圖檔](./docs/ood_uml.png)
* **說明**：
  * 導入 **Abstract Factory Pattern**：以 `AbstractThemeWidgetFactory` 統一建立同一種主題的三個 Strategy，由 `Theme` 持有。
  * 導入 **Strategy Pattern**：每種控制項各自持有對應的 Strategy 介面。
  * 將三種控制項抽象成 `Widget`，讓 `ASCIIUI` 以相同的方式顯示控制項與套用主題。
  * 以 `UICore`、`BasicASCIITheme`、`PrettyASCIITheme` 三個 package 區分套件核心與主題插件。
* **歷史紀錄**：設計過程中的舊版 OOD 圖保存在 [`docs/歷史紀錄/`](./docs/歷史紀錄/)，記錄了逐步察覺的 Forces：
  * [v1](./docs/歷史紀錄/OOD_v1.png)：套用策略模式後，`Theme` 仍以 `if-else` 判斷要建立哪一種 Strategy。**Force-生命週期約束**（選定主題後才能建立 Strategy）與 **Force-擴充性 (OCP)** 互相衝突。
  * [v2](./docs/歷史紀錄/OOD_v2.png)：為每種控制項各套用一次工廠方法，產生了多種工廠；但 **Force-一致性** 要求三個工廠所生產的 Strategy 必須屬於同一種主題，因此進一步改為抽象工廠模式。

### 3. 系統循序圖 (Sequence Diagram)
* **檔案連結**：[循序圖圖檔](./docs/ood_sequence_diagram.png)
* **說明**：描繪使用者呼叫 `ASCIIUI.display()` 取得畫面的過程，使用者只需要面對 `ASCIIUI` 這個入口。

---

## ▶️ 執行方式

執行 `Main`，會以同一組控制項先後印出基礎風與漂亮風的畫面：
```java
ASCIIUI asciiui = new ASCIIUI(13, 22); // 高、寬
asciiui.addButton(3, 1, "Hi, I miss u", new Padding(1, 0));
asciiui.addButton(3, 6, "No", new Padding(1, 0));
asciiui.addButton(12, 6, "Yes", new Padding(1, 0));
asciiui.addText(4, 4, "Do u love me ?\nPlease tell...");
asciiui.addNumberedList(3, 9, List.of("Let's Travel", "Back to home", "Have dinner"));
System.out.println(asciiui.display());

// 只需一行就能切換主題
asciiui.setAsciiTheme(new PrettyASCIIThemeFactory());
System.out.println(asciiui.display());
```

基礎風：
```text
......................
.  +--------------+  .
.  | Hi, I miss u |  .
.  +--------------+  .
.   Do u love me ?   .
.   Please tell...   .
.  +----+   +-----+  .
.  | No |   | Yes |  .
.  +----+   +-----+  .
.  1. Let's Travel   .
.  2. Back to home   .
.  3. Have dinner    .
......................
```

漂亮風：
```text
......................
.  ┌──────────────┐  .
.  │ Hi, I miss u │  .
.  └──────────────┘  .
.   DO U LOVE ME ?   .
.   PLEASE TELL...   .
.  ┌────┐   ┌─────┐  .
.  │ No │   │ Yes │  .
.  └────┘   └─────┘  .
.  I. Let's Travel   .
.  II. Back to home  .
.  III. Have dinner  .
......................
```
