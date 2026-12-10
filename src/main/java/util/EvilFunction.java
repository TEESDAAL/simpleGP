package util;

public interface EvilFunction<T> {
    <S extends T> S apply(int index, S value);
}
