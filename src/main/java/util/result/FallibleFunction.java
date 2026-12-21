package util.result;

import java.util.function.Function; /**
 * Represents a Function which can also throw an error instead of completing.
 * This is a functional interface whose functional method is runThrows().
 *
 * @author Alan Teesdale
 */
public interface FallibleFunction<T, R> extends Function<T, R> {
    @Override
    default R apply(T value) {
        try {
            return this.applyThrows(value);
        } catch (final Throwable e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Runs the operation.
     *
     * @throws Exception if the operation errors
     */
    R applyThrows(T value) throws Throwable;
}
