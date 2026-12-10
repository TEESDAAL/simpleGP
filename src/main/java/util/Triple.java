package util;

import util.sequence.Sequence;

import java.util.function.Function;


/**
 * A record representing a triple of values.
 *
 * @param <A>    The type of the first value
 * @param <B>    The type of the second value
 * @param first  The first value in the pair
 * @param second The second value in the pair
 */
public record Triple<T, A extends T, B extends T, C extends T>(
        A first,
        B second,
        C third
) implements Tuple<T, Triple<T, A, B, C>> {

    /**
     * Creates a new pair with the given values.
     *
     * @param <A>    The type of the first value
     * @param <B>    The type of the second value
     * @param first  The first value
     * @param second The second value
     * @return A new pair containing the provided values
     */
    public static <T, A extends T, B extends T, C extends T> Triple<T, A, B, C> of(
            A first,
            B second,
            C third
    ) {
        return new Triple<>(first, second, third);
    }

    /**
     * Folds the values in this pair to a new value using the provided function.
     *
     * @param <T>    The type of the new value
     * @param mapper a function that maps the first and second values to a new value
     * @return the result of applying the mapping function to the values in this pair
     */
    public <R> R reduce(final TriFunction<? super A, ? super B, ? super C, R> mapper) {
        return mapper.apply(this.first, this.second, this.third);
    }

    /**
     * Maps the values in this pair to new values using the provided
     * mapping functions.
     *
     * @param <U>          The type of the new first value
     * @param <V>          The type of the new second value
     * @param <W>          the type of the new third value
     * @param firstMapper  The function to map the first value
     * @param secondMapper The function to map the second value
     * @param thirdMapper  The function to map the third value
     * @return The new pair containing the mapped values
     */
    public <S, U extends S, V extends S, W extends S> Triple<S, U, V, W> map(
            Function<? super A, ? extends U> firstMapper,
            Function<? super B, ? extends V> secondMapper,
            Function<? super C, ? extends W> thirdMapper
    ) {
        return new Triple<>(
                firstMapper.apply(this.first),
                secondMapper.apply(this.second),
                thirdMapper.apply(this.third)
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
    public <U extends T> Triple<T, U, B, C> mapFirst(
            final Function<? super A, ? extends U> firstMapper
    ) {
        return new Triple<>(firstMapper.apply(this.first), this.second, this.third);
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
    public <V extends T> Triple<T, A, V, C> mapSecond(
            Function<? super B, ? extends V> secondMapper
    ) {
        return new Triple<>(this.first, secondMapper.apply(this.second), this.third);
    }


    /**
     * Maps the third value in this pair to a new value using the
     * provided mapping function, while keeping the first value
     * unchanged.
     *
     * @param <V>         The type of the new second value
     * @param thirdMapper The function to map the second value
     * @return The new pair containing the unchanged first value and
     * the mapped second value
     */
    public <V extends T> Triple<T, A, B, V> mapThird(
            final Function<? super C, ? extends V> thirdMapper
    ) {
        return new Triple<>(this.first, this.second, thirdMapper.apply(this.third));
    }

    @Override
    public int size() {
        return 3;
    }

    @Override
    public Sequence<T> sequence() {
        return Sequence.of(first, second, third);
    }

    @Override
    public Triple<T, A, B, C> map(EvilFunction<T> mapper) {
        return Triple.of(
                mapper.apply(0, first),
                mapper.apply(1, second),
                mapper.apply(2, third)
        );
    }

    @Override
    public T getOrThrow(int index) {
        return switch (index) {
            case 0 -> first;
            case 1 -> second;
            case 2 -> third;
            default -> throw new IndexOutOfBoundsException(
                    "Index " + index + " out of bounds for Triple."
            );
        };
    }
}
