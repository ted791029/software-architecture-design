package framework.core.ioc;

public interface ScopeStrategy {
    Object resolve(Component component);

    /**
     * 註解只能攜帶 Class 常數，故由此把宣告的 Scope 型別轉成實體。
     */
    static ScopeStrategy of(Class<? extends ScopeStrategy> type) {
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    "Scope " + type.getName() + " must provide a public no-arg constructor", e);
        }
    }
}
