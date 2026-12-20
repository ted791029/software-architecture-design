package framework.converter;

import framework.core.router.TypeConverter;

public class BooleanConverter extends TypeConverter {
    public BooleanConverter() {
        this(null);
    }

    public BooleanConverter(TypeConverter next) {
        super(next, boolean.class, Boolean.class);
    }

    @Override
    protected Object handling(String value, Class<?> type) {
        return Boolean.parseBoolean(value);
    }
}
