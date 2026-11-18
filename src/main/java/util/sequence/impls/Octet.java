package util.sequence.impls;

import util.sequence.Sequence;
import util.sequence.utils.EnumeratedConsumer;
import util.sequence.utils.EnumeratedFunction;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

public interface Octet<E> extends Sequence<E> {
    static <E> Octet<E> of(
            E first,
            E second,
            E third,
            E fourth,
            E fifth,
            E sixth,
            E seventh,
            E eighth
    ) {
        return new OctetImpl<>(
                first,
                second,
                third,
                fourth,
                fifth,
                sixth,
                seventh,
                eighth
        );
    }

    E first();

    E second();

    E third();

    E fourth();

    E fifth();

    E sixth();

    E seventh();

    E eighth();

    @Override
    <T> Octet<T> map(Function<E, T> mapper);

    @Override
    <T> Octet<T> enumeratedMap(EnumeratedFunction<E, T> mapper);
}

record OctetImpl<E>(
        E first,
        E second,
        E third,
        E fourth,
        E fifth,
        E sixth,
        E seventh,
        E eighth
) implements Octet<E> {
    @Override
    public List<E> list() {
        return List.of(
                first,
                second,
                third,
                fourth,
                fifth,
                sixth,
                seventh,
                eighth
        );
    }

    @Override
    public Stream<E> stream() {
        return Stream.of(
                first,
                second,
                third,
                fourth,
                fifth,
                sixth,
                seventh,
                eighth
        );
    }

    @Override
    public void forEach(Consumer<? super E> consumer) {
        consumer.accept(first);
        consumer.accept(second);
        consumer.accept(third);
        consumer.accept(fourth);
        consumer.accept(fifth);
        consumer.accept(sixth);
        consumer.accept(seventh);
        consumer.accept(eighth);
    }

    @Override
    public void enumerate(EnumeratedConsumer<? super E> consumer) {
        consumer.accept(0, first);
        consumer.accept(1, second);
        consumer.accept(2, third);
        consumer.accept(3, fourth);
        consumer.accept(4, fifth);
        consumer.accept(5, sixth);
        consumer.accept(6, seventh);
        consumer.accept(7, eighth);
    }

    @Override
    public <T> Octet<T> map(Function<E, T> mapper) {
        return new OctetImpl<>(
                mapper.apply(first),
                mapper.apply(second),
                mapper.apply(third),
                mapper.apply(fourth),
                mapper.apply(fifth),
                mapper.apply(sixth),
                mapper.apply(seventh),
                mapper.apply(eighth)
        );
    }

    @Override
    public <T> Octet<T> enumeratedMap(EnumeratedFunction<E, T> mapper) {
        return new OctetImpl<>(
                mapper.apply(0, first),
                mapper.apply(1, second),
                mapper.apply(2, third),
                mapper.apply(3, fourth),
                mapper.apply(4, fifth),
                mapper.apply(5, sixth),
                mapper.apply(6, seventh),
                mapper.apply(7, eighth)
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
            case 6 -> Optional.of(seventh);
            case 7 -> Optional.of(eighth);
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
            case 6 -> seventh;
            case 7 -> eighth;
            default -> throw new IndexOutOfBoundsException(
                    "Index " + index + " is out of bounds for an "
                    + "Octet, must be between 0 and 7"
            );
        };
    }

    @Override
    public int size() {
        return 8;
    }
}
