package util;

import util.sequence.utils.EnumeratedFunction;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public enum Utils {;

    public static int boolToInt(boolean bool) {
        if (bool) {
            return 1;
        }
        return 0;
    }

    public static <E, R> Stream<R> enumerate(
            List<E> list,
            EnumeratedFunction<E, R> f
    ) {
        return IntStream.range(0, list.size())
                .mapToObj(i -> f.apply(i, list.get(i)));
    }

    public static <E, R> IntStream enumerateToInt(
            List<E> list,
            IntElementToIntFunction<E> f
    ) {
        return IntStream.range(0, list.size())
                .map(i -> f.apply(i, list.get(i)));
    }
}
