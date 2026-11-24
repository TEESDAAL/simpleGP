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

public interface Trio<E> extends Sequence<E> {
    static <E> Trio<E> of(E first, E second, E third) {
        return new TrioImpl<>(first, second, third);
    }
    E first();
    E second();
    E third();

    @Override
    <T> Trio<T> map(Function<E, T> mapper);

    @Override
    <T> Trio<T> enumerate(EnumeratedFunction<E, T> mapper);
}

record TrioImpl<E>(E first, E second, E third) implements Trio<E> {
    @Override
    public List<E> list() {
        return List.of(first, second, third);
    }

    @Override
    public Stream<E> stream() {
        return Stream.of(first, second, third);
    }

    @Override
    public void forEach(Consumer<? super E> consumer) {
        consumer.accept(first);
        consumer.accept(second);
        consumer.accept(third);
    }
    @Override
    public void forEachEnumerated(EnumeratedConsumer<? super E> consumer) {
        consumer.accept(0, first);
        consumer.accept(1, second);
        consumer.accept(2, third);
    }

    @Override
    public <T> Trio<T> map(Function<E, T> mapper) {
        return new TrioImpl<>(
                mapper.apply(first),
                mapper.apply(second),
                mapper.apply(third)
        );
    }

    @Override
    public <T> Trio<T> enumerate(EnumeratedFunction<E, T> mapper) {
        return new TrioImpl<>(
                mapper.apply(0, first),
                mapper.apply(1, second),
                mapper.apply(2, third)
        );
    }

    @Override
    public Optional<E> get(int index) {
        return switch (index) {
            case 0 -> Optional.of(first);
            case 1 -> Optional.of(second);
            case 2 -> Optional.of(third);
            default -> Optional.empty();
        };
    }

    @Override
    public E getOrThrow(int index) {
        return switch (index) {
            case 0 -> first;
            case 1 -> second;
            case 2 -> third;
            default -> throw new IndexOutOfBoundsException(
                    "Index " + index + " is out of bounds for a Trio,"
                            + " must be either 0, 1, or 2"
            );
        };
    }

    @Override
    public int size() {
        return 3;
    }

    @Override
    public <R> R fold(R identity, BiFunction<R, E, R> accumulator) {
        return accumulator.apply(
                accumulator.apply(
                        accumulator.apply(identity, first),
                        second
                ),
                third
        );
    }
}
