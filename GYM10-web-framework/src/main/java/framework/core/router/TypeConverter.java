package framework.core.router;

import java.util.List;


public abstract class TypeConverter {
    private final List<Class<?>> targetTypeClasses;
    private TypeConverter next;

    protected TypeConverter(Class<?>... targetTypeClasses) {
        this(null, targetTypeClasses);
    }

    protected TypeConverter(TypeConverter next, Class<?>... targetTypeClasses) {
        this.next = next;
        this.targetTypeClasses = List.of(targetTypeClasses);
    }

    
    public void add(TypeConverter converter) {
        if (converter == null) {
            return;
        }
        TypeConverter tail = last();
        if (tail == converter) {
            return;
        }
        tail.next = converter;
    }

    public TypeConverter last() {
        TypeConverter current = this;
        while (current.next != null) {
            current = current.next;
        }
        return current;
    }


    public Object handle(String value, Class<?> type) {
        if (match(value, type)) {
            return handling(value, type);
        }
        if (next != null) {
            return next.handle(value, type);
        }
        throw new IllegalArgumentException("Unsupported parameter type " + type.getName());
    }

    protected boolean match(String value, Class<?> type) {
        return targetTypeClasses.contains(type);
    }

    protected abstract Object handling(String value, Class<?> type);

    public TypeConverter getNext() {
        return next;
    }
}
