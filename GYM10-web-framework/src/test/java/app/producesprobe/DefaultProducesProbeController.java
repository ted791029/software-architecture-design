package app.producesprobe;

import framework.core.annotation.compose.GetMapping;
import framework.core.annotation.compose.RestController;
import framework.core.annotation.meta.RequestMapping;

/**
 * 測試替身：驗證 spec [C] 的「回應格式由 Handler Method 的配置決定」。
 *
 * 為什麼放在 app 套件底下：App 啟動時呼叫 {@code scan("app")}，ClassScanner 以
 * {@code getResources("app")} 取得 classpath 上所有名為 app 的根目錄，測試執行時
 * target/test-classes/app 也在其中，此控制器因而與正式控制器走同一條註冊路徑。
 *
 * 本類別 class 層級「不」宣告 produces，用來驗證最外層的框架預設值。
 */
@RestController
@RequestMapping(path = "/api/probe/default")
public class DefaultProducesProbeController {

    /** 三層皆未宣告 → 框架預設 application/json。 */
    @GetMapping(path = "/inherited")
    public ProbeView inherited() {
        return new ProbeView("inherited");
    }

    /** method 層級宣告 XML → 不論請求長什麼樣都回 XML。 */
    @GetMapping(path = "/xml", produces = "application/xml")
    public ProbeView xml() {
        return new ProbeView("xml");
    }

    /** spec [C]：配置的 content-type 未被支援時拋例外中斷請求，回 500。 */
    @GetMapping(path = "/unsupported", produces = "application/pdf")
    public ProbeView unsupported() {
        return new ProbeView("unsupported");
    }

    public static class ProbeView {
        private String value;

        public ProbeView() {
        }

        public ProbeView(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }
}
