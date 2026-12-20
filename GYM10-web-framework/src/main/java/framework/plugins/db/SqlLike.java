package framework.plugins.db;

/**
 * LIKE 的萬用字元處理：% 與 _ 在 LIKE 裡是萬用字元，使用者輸入的關鍵字若原封不動送進去，
 * 「字面包含」的語意就會走樣（例如輸入 % 會變成查全部）。
 *
 * 轉義字元與 SQL 裡的 ESCAPE 子句必須成對出現，少了任何一邊轉義都會失效，
 * 因此把兩者放在一起：SQL 拼上 {@link #ESCAPE_CLAUSE}，參數過 {@link #contains(String)}。
 */
public final class SqlLike {
    private static final String ESCAPE_CHARACTER = "\\";

    /** 接在 LIKE ? 之後，告訴資料庫用哪個字元做轉義。 */
    public static final String ESCAPE_CLAUSE = "ESCAPE '" + ESCAPE_CHARACTER + "'";

    private SqlLike() {
    }

    /** 產生「字面包含 keyword」的 LIKE 參數。 */
    public static String contains(String keyword) {
        return "%" + escape(keyword) + "%";
    }

    /**
     * 轉義字元自己得先被轉義，否則關鍵字裡的反斜線會把後一個字元吃掉。
     */
    public static String escape(String value) {
        return value.replace(ESCAPE_CHARACTER, ESCAPE_CHARACTER + ESCAPE_CHARACTER)
                .replace("%", ESCAPE_CHARACTER + "%")
                .replace("_", ESCAPE_CHARACTER + "_");
    }
}
