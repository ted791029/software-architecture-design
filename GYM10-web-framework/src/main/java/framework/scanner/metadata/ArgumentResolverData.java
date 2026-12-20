package framework.scanner.metadata;

public class ArgumentResolverData {
    private final Class<?> clazz;

    public ArgumentResolverData(Class<?> clazz) {
        this.clazz = clazz;
    }

    public Class<?> getClazz() {
        return clazz;
    }
}
