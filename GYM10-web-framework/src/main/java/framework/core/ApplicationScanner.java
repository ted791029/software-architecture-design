package framework.core;

/**
 * 啟動期掃描的擴充點：核心只依賴此介面，掃描的實作方式（註解、設定檔…）可自由抽換。
 */
public interface ApplicationScanner {
    void scan();
}
