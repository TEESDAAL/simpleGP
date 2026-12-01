package util.sequence;

import util.sequence.impls.Duo;
import util.sequence.impls.Quartet;
import util.sequence.impls.Solo;
import util.sequence.impls.Trio;
import util.sequence.utils.EnumeratedConsumer;
import util.sequence.utils.EnumeratedFunction;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * An interface for immutable collections of 1 or more elements.
 *
 * @param <E> The element type
 */
public interface Sequence<E> extends Iterable<E> {
    static <E> Solo<E> of(E element) {
        return Solo.of(element);
    }

    static <E> Duo<E> of(E first, E second) {
        return Duo.of(first, second);
    }

    static <E> Trio<E> of(E first, E second, E third) {
        return Trio.of(first, second, third);
    }

    static <E> Quartet<E> of(E first, E second, E third, E fourth) {
        return Quartet.of(first, second, third, fourth);
    }

//    static <E> Quintet<E> of(
//            E first,
//            E second,
//            E third,
//            E fourth,
//            E fifth
//    ) {
//        return Quintet.of(first, second, third, fourth, fifth);
//    }
//
//    static <E> Sextet<E> of(
//            E first,
//            E second,
//            E third,
//            E fourth,
//            E fifth,
//            E sixth
//    ) {
//        return Sextet.of(first, second, third, fourth, fifth, sixth);
//    }
//
//    static <E> Septet<E> of(
//            E first,
//            E second,
//            E third,
//            E fourth,
//            E fifth,
//            E sixth,
//            E seventh
//    ) {
//        return Septet.of(
//                first,
//                second,
//                third,
//                fourth,
//                fifth,
//                sixth,
//                seventh
//        );
//    }
//
//    static <E> Octet<E> of(
//            E first,
//            E second,
//            E third,
//            E fourth,
//            E fifth,
//            E sixth,
//            E seventh,
//            E eighth
//    ) {
//        return Octet.of(
//                first,
//                second,
//                third,
//                fourth,
//                fifth,
//                sixth,
//                seventh,
//                eighth
//        );
//    }
//
//    static <E> Nonet<E> of(
//            E first,
//            E second,
//            E third,
//            E fourth,
//            E fifth,
//            E sixth,
//            E seventh,
//            E eighth,
//            E ninth
//    ) {
//        return Nonet.of(
//                first,
//                second,
//                third,
//                fourth,
//                fifth,
//                sixth,
//                seventh,
//                eighth,
//                ninth
//        );
//    }
//
//    static <E> Decet<E> of(
//            E first,
//            E second,
//            E third,
//            E fourth,
//            E fifth,
//            E sixth,
//            E seventh,
//            E eighth,
//            E ninth,
//            E tenth
//    ) {
//        return Decet.of(
//                first,
//                second,
//                third,
//                fourth,
//                fifth,
//                sixth,
//                seventh,
//                eighth,
//                ninth,
//                tenth
//        );
//    }

    /**
     * @return This sequence as a list.
     */
    List<E> list();

    /**
     * @return this sequence as a stream.
     */
    Stream<E> stream();

    /**
     * Calls the consumer on all elements of this sequence in order.
     *
     * @param consumer the Consumer to run over all elements.
     */
    void forEach(Consumer<? super E> consumer);

    /**
     * Calls the consumer on all elements of this sequence in order.
     *
     * @param consumer the Consumer to run over all elements.
     */
    void forEachEnumerated(EnumeratedConsumer<? super E> consumer);

    /**
     * Maps this sequence using the mapper.
     * Note: All implementations should override this to preserve the type.
     *
     * @param mapper The element mapper.
     * @param <T>    The type of the returned sequence.
     * @return The new sequence produced by the mapper.
     */
    <T> Sequence<T> map(Function<E, T> mapper);

    /**
     * Maps this sequence using the mapper.
     * Note: All implementations should override this to preserve the type.
     *
     * @param mapper The element mapper.
     * @param <T>    The type of the returned sequence.
     * @return The new sequence produced by the mapper.
     */
    <T> Sequence<T> enumerate(EnumeratedFunction<E, T> mapper);

    Optional<E> get(int index);

    E getOrThrow(int index);

    int size();

    @Override
    default Iterator<E> iterator() {
        final var self = this;
        return new Iterator<>() {
            int count = 0;

            @Override
            public boolean hasNext() {
                return count < self.size();
            }

            @Override
            public E next() {
                final E elem = self.getOrThrow(count);
                count += 1;
                return elem;
            }
        };
    }

    <R> R fold(R identity, BiFunction<R, E, R> accumulator);
}
