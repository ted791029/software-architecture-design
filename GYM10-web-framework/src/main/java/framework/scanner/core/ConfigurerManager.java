package framework.scanner.core;

import java.util.List;
import java.util.Map;

public class ConfigurerManager {
    private final List<AbstractConfigurer<?>> configurers;

    /**
     * 元件必須先進容器，之後的序列化插件、異常處理器與路由才有實體可解析。
     */
    public ConfigurerManager(AbstractConfigurer<?>... configurers) {
        this.configurers = List.of(configurers);
    }

    /**
     * 整批解讀結果原樣轉發，由各 Configurer 自行認領；此處只負責維持套用的先後次序。
     */
    public void configure(Map<Class<?>, List<?>> datas) {
        for (AbstractConfigurer<?> configurer : configurers) {
            configurer.configure(datas);
        }
    }
}
