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

public interface Quartet<E> extends Sequence<E> {
    static <E> Quartet<E> of(E first, E second, E third, E fourth) {
        return new QuartetImpl<>(first, second, third, fourth);
    }
    E first();
    E second();
    E third();
    E fourth();
    @Override
    <T> Quartet<T> map(Function<E, T> mapper);
    @Override
    <T> Quartet<T> enumerate(EnumeratedFunction<E, T> mapper);
}

record QuartetImpl<E>(E first, E second, E third, E fourth) implements Quartet<E> {
    @Override
    public List<E> list() {
        return List.of(first, second, third, fourth);
    }

    @Override
    public Stream<E> stream() {
        return Stream.of(first, second, third, fourth);
    }

    @Override
    public void forEach(Consumer<? super E> consumer) {
        consumer.accept(first);
        consumer.accept(second);
        consumer.accept(third);
        consumer.accept(fourth);
    }

    @Override
    public void forEachEnumerated(EnumeratedConsumer<? super E> consumer) {
        consumer.accept(0, first);
        consumer.accept(1, second);
        consumer.accept(2, third);
        consumer.accept(3, fourth);
    }

    @Override
    public <T> Quartet<T> map(Function<E, T> mapper) {
        return new QuartetImpl<>(
                mapper.apply(first),
                mapper.apply(second),
                mapper.apply(third),
                mapper.apply(fourth)
        );
    }

    @Override
    public <T> Quartet<T> enumerate(EnumeratedFunction<E, T> mapper) {
        return new QuartetImpl<>(
                mapper.apply(0, first),
                mapper.apply(1, second),
                mapper.apply(2, third),
                mapper.apply(3, fourth)
        );
    }

    @Override
    public Optional<E> get(int index) {
        return switch (index) {
            case 0 -> Optional.of(first);
            case 1 -> Optional.of(second);
            case 2 -> Optional.of(third);
            case 3 -> Optional.of(fourth);
            default -> Optional.empty();
        };
    }

    @Override
    public E getOrThrow(int index) {
        return switch (index) {
            case 0 -> first;
            case 1 -> second;
            case 2 -> third;
            case 3 -> fourth;
            default -> throw new IndexOutOfBoundsException(
                    "Index " + index + " is out of bounds for a Quartet,"
                    + " must be either 0, 1, 2 or 3"
            );
        };
    }

    @Override
    public int size() {
        return 4;
    }

    @Override
    public <R> R fold(R identity, BiFunction<R, E, R> accumulator) {
        return accumulator.apply(
                accumulator.apply(
                    accumulator.apply(
                            accumulator.apply(identity, first),
                            second
                    ),
                    third
                ),
                fourth
        );
    }
}
