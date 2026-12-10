package util;

import util.sequence.Sequence;

/**
 * A record representing four values.
 *
 * @param <A> the type of the first value
 * @param <B> the type of the second value
 * @param <C> the type of the third value
 * @param <D> the type of the fourth value
 */
public record Quadruple<T, A extends T, B extends T, C extends T, D extends T>(
        A first,
        B second,
        C third,
        D fourth
) implements Tuple<T, Quadruple<T, A, B, C, D>> {
    public static <
            T,
            A extends T,
            B extends T,
            C extends T,
            D extends T
    > Quadruple<T, A, B, C, D> of(
            A first, B second, C third, D fourth
    ) {
        return new Quadruple<>(first, second, third, fourth);
    }

    public <R> R reduce(
            QuadFunction<? super A, ? super B, ? super C, ? super D, R> mapper
    ) {
        return mapper.apply(first, second, third, fourth);
    }

    @Override
    public int size() {
        return 4;
    }

    @Override
    public Sequence<T> sequence() {
        return Sequence.of(first, second, third, fourth);
    }

    @Override
    public Quadruple<T, A, B, C, D> map(EvilFunction<T> mapper) {
        return new Quadruple<>(
                mapper.apply(0, first),
                mapper.apply(1, second),
                mapper.apply(2, third),
                mapper.apply(3, fourth)
        );
    }

    @Override
    public T getOrThrow(int index) {
        return switch (index) {
            case 0 -> first;
            case 1 -> second;
            case 2 -> third;
            case 3 -> fourth;
            default -> throw new IndexOutOfBoundsException(
                    "Index " + index + "out of bounds for Quadruple."
            );
        };
    }
}
