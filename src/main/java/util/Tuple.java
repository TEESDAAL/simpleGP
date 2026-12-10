package util;

import util.sequence.Sequence;

public interface Tuple<T, Self extends Tuple<T, Self>> {
    /**
     * @return The number of elements in the tuple
     */
    int size();

    Sequence<T> sequence();

    Self map(EvilFunction<T> mapper);
    T getOrThrow(int index);
}
