package framework.converter;

import framework.core.router.TypeConverter;

public class StringConverter extends TypeConverter {
    public StringConverter() {
        this(null);
    }

    public StringConverter(TypeConverter next) {
        super(next, String.class);
    }

    @Override
    protected Object handling(String value, Class<?> type) {
        return value;
    }
}
