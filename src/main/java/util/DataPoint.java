package util;

public record DataPoint<X, Y>(X x, Y y) {
    public static <X, Y> DataPoint<X, Y> of(X x, Y y) {
        return new DataPoint<>(x, y);
    }
}
