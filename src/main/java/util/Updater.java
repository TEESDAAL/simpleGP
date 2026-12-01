package util;

import java.util.function.Function;

public interface Updater<T> extends Function<T, T> {
    T apply(T oldValue);
}
