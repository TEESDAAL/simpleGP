package util;

import java.util.function.BiFunction;
import java.util.function.Function;

public record DataPoint<X, Y>(X x, Y y) {
    public static <X, Y> DataPoint<X, Y> of(X x, Y y) {
        return new DataPoint<>(x, y);
    }
    <NewX> DataPoint<NewX, Y> mapX(Function<X, NewX> mapper) {
        return new DataPoint<>(mapper.apply(x), y);
    }

    <NewY> DataPoint<X, NewY> mapY(Function<Y, NewY> mapper) {
        return new DataPoint<>(x, mapper.apply(y));
    }

    <R> R reduce(BiFunction<X, Y, R> combiner) {
        return combiner.apply(x, y);
    }
}
