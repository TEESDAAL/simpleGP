package gp.core.initializer;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.Terminal;
import util.Cache;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;


/**
 * Record representing a typed terminal node with its return type.
 *
 */
public final class TypedTerminal<T, R> {
    record Key<T, R>(String name, Function<T, R> terminal, TypeToken<R> returnType) {}
    private final String name;
    private final Function<T, R> terminal;
    private final TypeToken<R> returnType;

    private static final Map<Key<?, ?>, TypedTerminal<?, ?>> CACHED_CACHE
            = new ConcurrentHashMap<>();

    private static final Map<Key<?, ?>, TypedTerminal<?, ?>> UNCACHED_CACHE
            = new ConcurrentHashMap<>();

    /**
     * @param name       The name of the terminal
     * @param terminal   The extractor function
     * @param returnType The return type class
     */
    private TypedTerminal(
            String name,
            Function<T, R> terminal,
            TypeToken<R> returnType
    ) {
        this.name = name;
        this.terminal = terminal;
        this.returnType = returnType;
    }

    /**
     * Creates a new typed terminal.
     *
     * @param <T>        The terminal input type
     * @param <R>        The return type
     * @param name       The name of the terminal
     * @param terminal   The extractor function
     * @param returnType The return type class
     * @return A new typed terminal
     */
    @SuppressWarnings("unchecked")
    public static <T, R> TypedTerminal<T, R> of(
            String name,
            Function<T, R> terminal,
            TypeToken<R> returnType
    ) {
        return (TypedTerminal<T, R>) CACHED_CACHE.computeIfAbsent(
                new Key<>(name, terminal, returnType),
                _ -> new TypedTerminal<>(
                name,
                Cache.cacheFunction(terminal),
                returnType
                )
        );
    }

    /**
     * Creates a terminal without caching.
     *
     * @param name       the terminal name
     * @param terminal   the terminal function
     * @param returnType the return type class
     * @param <T>        the terminal input type
     * @param <R>        the return type
     * @return a typed terminal
     */
    @SuppressWarnings("unchecked")
    public static <T, R> TypedTerminal<T, R> uncached(
            String name,
            final Function<T, R> terminal,
            final TypeToken<R> returnType
    ) {
        return (TypedTerminal<T, R>) UNCACHED_CACHE.computeIfAbsent(
                new Key<>(name, terminal, returnType),
                _ -> new TypedTerminal<>(
                        name,
                        terminal,
                        returnType
                )
        );
    }

    public String name() {
        return name;
    }

    public Terminal<T, R> toTerminal() {
        return Terminal.of(this.name, this.terminal, this.returnType);
    }

    public Function<T, R> terminal() {
        return terminal;
    }

    public TypeToken<R> returnType() {
        return returnType;
    }

    @Override
    public String toString() {
        return "TypedTerminal["
               + "name=" + name + ", "
               + "terminal=" + terminal + ", "
               + "returnType=" + returnType + ']';
    }

}
