package util.stream_util;

import util.Mutable;

import java.util.Optional;
import java.util.Spliterator;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Utility class for zipping two streams together.
 */
public enum StreamZipper {;

    /**
     * Zips two streams together using a provided function.
     * The resulting stream will have a length equal to the
     * shorter of the two input streams.
     *
     * @param a   The first stream
     * @param b   The second stream
     * @param fn  The function to combine elements from the two streams
     * @param <A> The type of elements in the first stream
     * @param <B> The type of elements in the second stream
     * @param <R> The type of elements in the resulting stream
     * @return A stream of results from applying the function to
     * pairs of elements from the input streams
     */
    public static <A, B, R> Stream<R> zip(
            Stream<A> a,
            Stream<B> b,
            BiFunction<Optional<A>, Optional<B>, R> fn
    ) {
        return StreamSupport.stream(
                spliteratorOpts(a.spliterator(), b.spliterator(), fn),
                a.isParallel() && b.isParallel()
        );
    }

    /**
     * Zips two streams together using a provided function.
     * Throws if the two streams have different lengths.
     *
     * @param a   The first stream
     * @param b   The second stream
     * @param fn  The function to combine elements from the two streams
     * @param <A> The type of elements in the first stream
     * @param <B> The type of elements in the second stream
     * @param <R> The type of elements in the resulting stream
     * @return A stream of results from applying the function to
     * pairs of elements from the input streams
     */
    public static <A, B, R> Stream<R> zipOrThrow(
            Stream<A> a,
            Stream<B> b,
            BiFunction<A, B, R> fn
    ) {
        return StreamSupport.stream(
                spliterator(a.spliterator(), b.spliterator(), fn),
                a.isParallel() && b.isParallel()
        );
    }

    /**
     * Zips two streams together using a provided function.
     * The resulting stream will have a length equal to the
     * shorter of the two input streams.
     *
     * @param a   The first stream
     * @param b   The second stream
     * @param fn  The function to combine elements from the two streams
     * @param <A> The type of elements in the first stream
     * @param <B> The type of elements in the second stream
     * @param <R> The type of elements in the resulting stream
     * @return A stream of results from applying the function to
     * pairs of elements from the input streams
     */
    public static <A, B, R> Stream<R> zipToSmallest(
            Stream<A> a,
            Stream<B> b,
            BiFunction<A, B, R> fn
    ) {
        return StreamSupport.stream(
                defensiveSpliterator(
                        a.spliterator(),
                        b.spliterator(),
                        fn
                ),
                a.isParallel() && b.isParallel()
        );
    }


    private static <A, B, R> Spliterator<R> defensiveSpliterator(
            Spliterator<A> a,
            Spliterator<B> b,
            BiFunction<A, B, R> fn
    ) {
        return new ZipMethod<>(a, b, fn) {
            @Override
            public boolean progress(
                    A a,
                    B b,
                    Consumer<? super R> action
            ) {
                if (a == null || b == null) {
                    return false;
                }

                action.accept(this.fn.apply(a, b));
                return true;
            }

            @Override
            public Spliterator<R> trySplit() {
                return spliterator(
                        a.trySplit(), b.trySplit(), fn
                );
            }
        };

    }

    private static <A, B, R> Spliterator<R> spliterator(
            Spliterator<A> a, Spliterator<B> b,
            BiFunction<A, B, R> fn
    ) {
        return new ZipMethod<>(a, b, fn) {
            @Override
            public boolean progress(
                    A a,
                    B b,
                    Consumer<? super R> action
            ) {
                if (a == null && b == null) {
                    return false;
                }
                if (a == null || b == null) {
                    throw new IllegalArgumentException(
                            "Tried to zip two streams with different sizes"
                    );
                }

                action.accept(this.fn.apply(a, b));

                return true;
            }

            @Override
            public Spliterator<R> trySplit() {
                return spliterator(
                        a.trySplit(), b.trySplit(), fn
                );
            }
        };

    }

    private static <A, B, R> Spliterator<R> spliteratorOpts(
            Spliterator<A> a, Spliterator<B> b,
            BiFunction<Optional<A>, Optional<B>, R> fn
    ) {
        return new ZipMethod<>(a, b, fn) {
            @Override
            public boolean progress(
                    A a,
                    B b,
                    Consumer<? super R> action
            ) {
                if (a == null && b == null) {
                    return false;
                }

                action.accept(this.fn.apply(
                        Optional.ofNullable(a),
                        Optional.ofNullable(b)
                ));

                return true;
            }

            @Override
            public Spliterator<R> trySplit() {
                return spliteratorOpts(
                        a.trySplit(), b.trySplit(), fn
                );
            }
        };
    }
}


abstract class ZipMethod<A, B, C, D, R> implements Spliterator<R> {
    final Spliterator<A> a;
    final Spliterator<B> b;
    final BiFunction<C, D, R> fn;

    ZipMethod(
            Spliterator<A> a,
            Spliterator<B> b,
            BiFunction<C, D, R> fn
    ) {
        this.a = a;
        this.b = b;
        this.fn = fn;
    }

    @Override
    public final boolean tryAdvance(Consumer<? super R> action) {
        final Mutable<A> aBox = Mutable.of(null);
        final Mutable<B> bBox = Mutable.of(null);
        final boolean aHasNext = a.tryAdvance(aBox::set);
        final boolean bHasNext = b.tryAdvance(bBox::set);
        assert aHasNext == (aBox.get() != null)
               && bHasNext == (bBox.get() != null);

        return progress(aBox.get(), bBox.get(), action);
    }

    public abstract boolean progress(
            A a,
            B b,
            Consumer<? super R> action
    );

    @Override
    public final long estimateSize() {
        return Math.min(a.estimateSize(), b.estimateSize());
    }

    @Override
    public final int characteristics() {
        return a.characteristics() & b.characteristics()
               & ~(Spliterator.SORTED | Spliterator.DISTINCT);
    }
}
