package app.producesprobe;

import app.producesprobe.DefaultProducesProbeController.ProbeView;
import framework.core.annotation.compose.GetMapping;
import framework.core.annotation.compose.RestController;
import framework.core.annotation.meta.RequestMapping;

/**
 * 測試替身：class 層級宣告 produces，對應 spec [B2]
 *「開發者可能會透過某種方式將 UserController 的所有回應，配置成 application/json content-type 格式」。
 * 此處刻意配置成 XML，才能與框架預設值（JSON）區分開來。
 */
@RestController
@RequestMapping(path = "/api/probe/xml", produces = "application/xml")
public class XmlProducesProbeController {

    /** method 未宣告 → 繼承 class 層級的 XML。 */
    @GetMapping(path = "/inherited")
    public ProbeView inherited() {
        return new ProbeView("class-level");
    }

    /** method 宣告 JSON → 覆寫 class 層級的 XML。 */
    @GetMapping(path = "/overridden", produces = "application/json")
    public ProbeView overridden() {
        return new ProbeView("method-level");
    }
}
