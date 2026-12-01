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

public interface Duo<E> extends Sequence<E> {
    static <E> Duo<E> of(E first, E second) {
        return new DuoImpl<>(first, second);
    }
    E first();
    E second();

    @Override
    <T> Duo<T> map(Function<E, T> mapper);
    @Override
    <T> Duo<T> enumerate(EnumeratedFunction<E, T> mapper);

    <T> Duo<T> map(
            BiFunction<E, E, T> firstMapper,
            BiFunction<E, E, T> secondMapper
    );

    <R> R reduce(
            BiFunction<E, E, R> fold
    );
}

record DuoImpl<E>(E first, E second) implements Duo<E> {
    @Override
    public List<E> list() {
        return List.of(first, second);
    }

    @Override
    public Stream<E> stream() {
        return Stream.of(first, second);
    }

    @Override
    public void forEach(Consumer<? super E> consumer) {
        consumer.accept(first);
        consumer.accept(second);
    }

    @Override
    public void forEachEnumerated(EnumeratedConsumer<? super E> consumer) {
        consumer.accept(0, first);
        consumer.accept(1, second);
    }


    @Override
    public <T> Duo<T> map(Function<E, T> mapper) {
        return new DuoImpl<>(
                mapper.apply(first),
                mapper.apply(second)
        );
    }

    @Override
    public <T> Duo<T> enumerate(EnumeratedFunction<E, T> mapper) {
        return new DuoImpl<>(
                mapper.apply(0, first),
                mapper.apply(1, second)
        );
    }

    public <T> Duo<T> map(
            BiFunction<E, E, T> firstMapper,
            BiFunction<E, E, T> secondMapper
    ) {
        return new DuoImpl<>(
                firstMapper.apply(first, second),
                secondMapper.apply(first, second)
        );
    }

    public <R> R reduce(
            BiFunction<E, E, R> fold
    ) {
        return fold.apply(
                first,
                second
        );
    }

    @Override
    public Optional<E> get(int index) {
        return switch (index) {
            case 0 -> Optional.of(first);
            case 1 -> Optional.of(second);
            default -> Optional.empty();
        };
    }

    @Override
    public E getOrThrow(int index) {
        return switch (index) {
            case 0 -> first;
            case 1 -> second;
            default -> throw new IndexOutOfBoundsException(
                    "Index "+index +" is out of bounds for a Duo, must be either 0 or 1"
            );
        };
    }

    @Override
    public int size() {
        return 2;
    }

    @Override
    public <R> R fold(R identity, BiFunction<R, E, R> accumulator) {
        return accumulator.apply(accumulator.apply(identity, first), second);
    }
}
