package util;

import util.sequence.Sequence;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * A record representing a pair of values.
 *
 * @param <A>    The type of the first value
 * @param <B>    The type of the second value
 * @param first  The first value in the pair
 * @param second The second value in the pair
 */
public record Pair<T, A extends T, B extends T>(A first, B second)
        implements Tuple<T, Pair<T, A, B>> {

    /**
     * Creates a new pair with the given values.
     *
     * @param <A>    The type of the first value
     * @param <B>    The type of the second value
     * @param first  The first value
     * @param second The second value
     * @return A new pair containing the provided values
     */
    public static <T, A extends T, B extends T> Pair<T, A, B> of(A first, B second) {
        return new Pair<>(first, second);
    }

    /**
     * Folds the values in this pair to a new value using the provided function.
     *
     * @param <T>    The type of the new value
     * @param mapper a function that maps the first and second values to a new value
     * @return the result of applying the mapping function to the values in this pair
     */
    public <T> T reduce(final BiFunction<? super A, ? super B, T> mapper) {
        return mapper.apply(this.first, this.second);
    }

    /**
     * Maps the values in this pair to new values using the provided
     * mapping functions.
     *
     * @param <U>          The type of the new first value
     * @param <V>          The type of the new second value
     * @param firstMapper  The function to map the first value
     * @param secondMapper The function to map the second value
     * @return The new pair containing the mapped values
     */
    public <S, U extends S, V extends S> Pair<S, U, V> map(
            Function<? super A, ? extends U> firstMapper,
            Function<? super B, ? extends V> secondMapper
    ) {
        return new Pair<>(
                firstMapper.apply(this.first),
                secondMapper.apply(this.second)
        );
    }

    /**
     * Maps the first value in this pair to a new value using the
     * provided mapping function, while keeping the second value
     * unchanged.
     *
     * @param <U>         The type of the new first value
     * @param firstMapper The function to map the first value
     * @return The new pair containing the mapped first value and the
     * unchanged second value
     */
    public <U extends T> Pair<T, U, B> mapFirst(
            final Function<? super A, ? extends U> firstMapper
    ) {
        return new Pair<>(firstMapper.apply(this.first), this.second);
    }

    /**
     * Maps the second value in this pair to a new value using the
     * provided mapping function, while keeping the first value
     * unchanged.
     *
     * @param <V>          The type of the new second value
     * @param secondMapper The function to map the second value
     * @return The new pair containing the unchanged first value and
     * the mapped second value
     */
    public <V extends T> Pair<T, A, V> mapSecond(
            Function<? super B, ? extends V> secondMapper
    ) {
        return new Pair<>(this.first, secondMapper.apply(this.second));
    }

    @Override
    public int size() {
        return 3;
    }

    @Override
    public Sequence<T> sequence() {
        return Sequence.of(first, second);
    }

    @Override
    public Pair<T, A, B> map(EvilFunction<T> mapper) {
        return Pair.<T, A, B>of(
                mapper.<A>apply(0, first),
                mapper.<B>apply(1, second)
        );
    }

    @Override
    public T getOrThrow(int index) {
        return switch (index) {
            case 0 -> first;
            case 1 -> second;
            default -> throw new IllegalArgumentException(
                    "Tried to index into Pair with index" + index
            );
        };
    }


}
