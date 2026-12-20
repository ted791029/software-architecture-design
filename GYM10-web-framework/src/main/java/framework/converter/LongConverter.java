package framework.converter;

import framework.core.router.TypeConverter;

public class LongConverter extends TypeConverter {
    public LongConverter() {
        this(null);
    }

    public LongConverter(TypeConverter next) {
        super(next, long.class, Long.class);
    }

    @Override
    protected Object handling(String value, Class<?> type) {
        return Long.parseLong(value);
    }
}
