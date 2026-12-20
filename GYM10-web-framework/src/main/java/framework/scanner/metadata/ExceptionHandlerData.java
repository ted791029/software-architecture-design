package framework.scanner.metadata;

public class ExceptionHandlerData {
    private final Class<?> clazz;

    public ExceptionHandlerData(Class<?> clazz) {
        this.clazz = clazz;
    }

    public Class<?> getClazz() {
        return clazz;
    }
}
