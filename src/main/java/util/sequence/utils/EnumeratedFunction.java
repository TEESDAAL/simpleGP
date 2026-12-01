package util.sequence.utils;

public interface EnumeratedFunction<E, T> {
    T apply(int index, E element);
}
