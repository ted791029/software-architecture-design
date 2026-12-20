package framework.scanner.metadata;

public class TypeConverterData {
    private final Class<?> clazz;

    public TypeConverterData(Class<?> clazz) {
        this.clazz = clazz;
    }

    public Class<?> getClazz() {
        return clazz;
    }
}
