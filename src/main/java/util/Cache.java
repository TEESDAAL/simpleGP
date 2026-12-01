package util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;


public class Cache<K, V> {
    Map<K, V> cache = new ConcurrentHashMap<>();
    final Function<K, V> function;

    Cache(Function<K, V> function) {
        this.function = function;
    }

    public V compute(K key) {
        return cache.computeIfAbsent(key, function);
    }

    public static <R, T> Function<T, R> cacheFunction(Function<T, R> function) {
        final Cache<T, R> cache = new Cache<>(function);
        return cache::compute;
    }
}
