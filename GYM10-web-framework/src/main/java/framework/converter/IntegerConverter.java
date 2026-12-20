package framework.converter;

import framework.core.router.TypeConverter;

public class IntegerConverter extends TypeConverter {
    public IntegerConverter() {
        this(null);
    }

    public IntegerConverter(TypeConverter next) {
        super(next, int.class, Integer.class);
    }

    @Override
    protected Object handling(String value, Class<?> type) {
        return Integer.parseInt(value);
    }
}
