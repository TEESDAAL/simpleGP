package util.sequence.impls;

import util.sequence.Sequence;
import util.sequence.utils.EnumeratedConsumer;
import util.sequence.utils.EnumeratedFunction;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

public interface Sextet<E> extends Sequence<E> {
    static <E> Sextet<E> of(
            E first,
            E second,
            E third,
            E fourth,
            E fifth,
            E sixth
    ) {
        return new SextetImpl<>(
                first,
                second,
                third,
                fourth,
                fifth,
                sixth
        );
    }

    E first();

    E second();

    E third();

    E fourth();

    E fifth();

    E sixth();

    @Override
    <T> Sextet<T> map(Function<E, T> mapper);

    @Override
    <T> Sextet<T> enumeratedMap(EnumeratedFunction<E, T> mapper);
}

record SextetImpl<E>(
        E first,
        E second,
        E third,
        E fourth,
        E fifth,
        E sixth
) implements Sextet<E> {
    @Override
    public List<E> list() {
        return List.of(first, second, third, fourth, fifth, sixth);
    }

    @Override
    public Stream<E> stream() {
        return Stream.of(first, second, third, fourth, fifth, sixth);
    }

    @Override
    public void forEach(Consumer<? super E> consumer) {
        consumer.accept(first);
        consumer.accept(second);
        consumer.accept(third);
        consumer.accept(fourth);
        consumer.accept(fifth);
        consumer.accept(sixth);
    }

    @Override
    public void enumerate(EnumeratedConsumer<? super E> consumer) {
        consumer.accept(0, first);
        consumer.accept(1, second);
        consumer.accept(2, third);
        consumer.accept(3, fourth);
        consumer.accept(4, fifth);
        consumer.accept(5, sixth);
    }

    @Override
    public <T> Sextet<T> map(Function<E, T> mapper) {
        return new SextetImpl<>(
                mapper.apply(first),
                mapper.apply(second),
                mapper.apply(third),
                mapper.apply(fourth),
                mapper.apply(fifth),
                mapper.apply(sixth)
        );
    }

    @Override
    public <T> Sextet<T> enumeratedMap(EnumeratedFunction<E, T> mapper) {
        return new SextetImpl<>(
                mapper.apply(0, first),
                mapper.apply(1, second),
                mapper.apply(2, third),
                mapper.apply(3, fourth),
                mapper.apply(4, fifth),
                mapper.apply(5, sixth)
        );
    }

    @Override
    public Optional<E> get(int index) {
        return switch (index) {
            case 0 -> Optional.of(first);
            case 1 -> Optional.of(second);
            case 2 -> Optional.of(third);
            case 3 -> Optional.of(fourth);
            case 4 -> Optional.of(fifth);
            case 5 -> Optional.of(sixth);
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
            case 4 -> fifth;
            case 5 -> sixth;
            default -> throw new IndexOutOfBoundsException(
                    "Index " + index + " is out of bounds for a "
                    + "Sextet, must be between 0 and 5"
            );
        };
    }

    @Override
    public int size() {
        return 6;
    }
}
