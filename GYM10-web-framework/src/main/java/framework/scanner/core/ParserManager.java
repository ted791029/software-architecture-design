package framework.scanner.core;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ParserManager {
    private final List<AbstractParser<?, ?>> parsers;

    public ParserManager(AbstractParser<?, ?>... parsers) {
        this.parsers = List.of(parsers);
    }

    /**
     * 解讀結果以 Metadata 型別為索引交出，讓 Configurer 依型別認領，不必倚賴 Parser 的排列順序。
     */
    public Map<Class<?>, List<?>> parse(List<Class<?>> clazzs) {
        Map<Class<?>, List<?>> datas = new LinkedHashMap<>();
        for (AbstractParser<?, ?> parser : parsers) {
            Class<?> dataType = parser.getDataType();
            if (datas.containsKey(dataType)) {
                throw new IllegalStateException("Metadata 型別 " + dataType.getName() + " 由多個 Parser 解讀");
            }
            datas.put(dataType, parser.parse(clazzs));
        }
        return datas;
    }
}
