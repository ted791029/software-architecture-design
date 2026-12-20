package framework.scanner.core;

import java.util.List;
import java.util.Map;


public abstract class AbstractConfigurer<T> {
    private final Class<T> dataType;

    protected AbstractConfigurer(Class<T> dataType) {
        this.dataType = dataType;
    }

  
    public void configure(Map<Class<?>, List<?>> allDatas) {
        List<?> datas = allDatas.get(dataType);
        if (datas == null) {
            throw new IllegalStateException("找不到 " + dataType.getName() + " 的解讀結果");
        }
        for (Object data : datas) {
            configureItem(dataType.cast(data));
        }
    }

    protected abstract void configureItem(T data);
}
