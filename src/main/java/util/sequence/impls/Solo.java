package util.sequence.impls;

import util.sequence.Sequence;
import util.sequence.utils.EnumeratedConsumer;
import util.sequence.utils.EnumeratedFunction;

import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

public interface Solo<E> extends Sequence<E> {
    static <E> Solo<E> of(E element) {
        return new SoloImpl<>(element);
    }

    E element();

    @Override
    <T> Solo<T> map(Function<E, T> mapper);
    @Override
    <T> Solo<T> enumerate(EnumeratedFunction<E, T> mapper);

    @Override
    default int size() {
        return 1;
    }
}

record SoloImpl<E>(E element) implements Solo<E> {
    @Override
    public List<E> list() {
        return List.of(element);
    }

    @Override
    public Stream<E> stream() {
        return Stream.of(element);
    }

    @Override
    public void forEach(Consumer<? super E> consumer) {
        consumer.accept(element);
    }

    @Override
    public void forEachEnumerated(EnumeratedConsumer<? super E> consumer) {
        consumer.accept(0, element);
    }

    @Override
    public <T> Solo<T> map(Function<E, T> mapper) {
        return new SoloImpl<>(mapper.apply(element));
    }

    @Override
    public <T> Solo<T> enumerate(EnumeratedFunction<E, T> mapper) {
        return new SoloImpl<>(mapper.apply(0, element));
    }

    @Override
    public Optional<E> get(int index) {
        if (index == 0) {
            return Optional.of(element);
        }

        return Optional.empty();
    }

    @Override
    public E getOrThrow(int index) {
        if (index == 0) {
            return element;
        }
        throw new IndexOutOfBoundsException(
                "Index "+index+" is out of bounds for a Single, must be 0"
        );
    }

    @Override
    public <R> R fold(R identity, BiFunction<R, E, R> accumulator) {
        return accumulator.apply(identity, element);
    }
}
