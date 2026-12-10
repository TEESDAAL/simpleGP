package util.dataset;

import util.DataPoint;
import util.Mutable;
import util.Preconditions;
import util.random.RandomSource;
import util.stream_util.StreamZipper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.ToDoubleBiFunction;
import java.util.function.ToIntBiFunction;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * A helper interface for working with Labeled datasets.
 *
 * @param <X> the x value type
 * @param <Y> the y value type
 */
public interface DataSet<X, Y> extends Iterable<DataPoint<X, Y>> {

    static <X, Y> DataSet<X, Y> of(List<DataPoint<X, Y>> data) {
        return new DataSetImpl<>(data);
    }

    static <X, Y> DataSet<X, Y> of(List<X> input, List<Y> labels) {
        return DataSet.of(StreamZipper.zipOrThrow(
                input.stream(),
                labels.stream(),
                DataPoint::of
        ).toList());
    }

    /**
     * @return the full dataset as a list.
     */
    List<DataPoint<X, Y>> data();

    /**
     * @return the full dataset as a stream.
     */
    default Stream<DataPoint<X, Y>> stream() {
        return this.data().stream();
    }

    /**
     * @return the number of entries in the dataset.
     */
    default int size() {
        return this.data().size();
    }

    /**
     * Returns a stream of all x values in the dataset.
     *
     * @return a stream of x values
     */
    default Stream<X> xs() {
        return this.stream().map(DataPoint::x);
    }

    /**
     * Returns a stream of all y values in the dataset.
     *
     * @return a stream of y values
     */
    default Stream<Y> ys() {
        return this.stream().map(DataPoint::y);
    }

    default Iterator<DataPoint<X, Y>> iterator() {
        return this.stream().iterator();
    }

    /**
     * Applies a mapping function to each pair in the dataset.
     *
     * @param zipper the function that combines x and y values
     * @param <R>    the result type
     * @return a stream of mapped values
     */
    default <R> Stream<R> zip(BiFunction<X, Y, R> zipper) {
        return this.data().stream().map(datum -> zipper.apply(
                datum.x(),
                datum.y()
        ));
    }
    /**
     * Applies a mapping function to each pair in the dataset.
     *
     * @param zipper the function that combines x and y values
     * @return a stream of mapped values
     */
    default IntStream zipToInt(ToIntBiFunction<X, Y> zipper) {
        return this.data().stream().mapToInt(datum -> zipper.applyAsInt(
                datum.x(),
                datum.y()
        ));
    }

    /**
     * Applies a mapping function to each pair in the dataset.
     *
     * @param zipper the function that combines x and y values
     * @return a stream of mapped values
     */
    default DoubleStream zipToDouble(ToDoubleBiFunction<X, Y> zipper) {
        return this.data().stream().mapToDouble(datum -> zipper.applyAsDouble(
                datum.x(),
                datum.y()
        ));
    }

    /**
     * Randomly split a dataset according the given split percentages.
     * Note the last value is inferred so, randomSplit(rand, 0.1, 0.8), will give you
     * splits of [0.1, 0.8, 0.1].
     * Warning: This means you should never provide the final double value:
     * As randomSplit(rand, 0.1, 0.8, 0.1) will give splits of [0.1, 0.8, 0.1, 0.0]
     *
     * @param random           The source of randomness to do the split.
     * @param splitPercentages The % of the dataset each split should take up.
     * @return A list of split datasets, in the order of split percentages.
     */
    default List<DataSet<X, Y>> randomSplit(
            RandomSource random, double... splitPercentages
    ) {
        Preconditions.ensureTrue(
                Arrays.stream(splitPercentages).allMatch(p -> 0.0 <= p
                                                              && p
                                                                 <= 1.0),
                "Given split percentages "
                + Arrays.toString(splitPercentages)
                + " contains a probability not in [0, 1]"
        );
        Preconditions.ensureTrue(
                Arrays.stream(splitPercentages).sum() <= 1.0,
                "Given split percentages sum to greater than 1"
        );
        return randomSplit(
                random,
                Arrays.stream(splitPercentages)
                        .mapToInt(p -> (int) (p * this.size()))
                        .toArray()
        );
    }

    default TrainTestSplit<DataSet<X, Y>> testTrainSplit(
            RandomSource random,
            double trainingPercentage,
            double testPercentage
    ) {
        Preconditions.ensureTrue(
                trainingPercentage + testPercentage == 1.0,
                "Split percents must add up to 1.0, currently "
                +trainingPercentage + testPercentage
        );
        final List<DataSet<X, Y>> split = this.randomSplit(random, trainingPercentage);
        assert split.size() == 2;
        return new TrainTestSplit<>(
                split.getFirst(),
                split.getLast()
        );
    }

    default TrainValidationTestSplit<DataSet<X, Y>> trainValidationTestSplit(
            RandomSource random,
            double trainingPercentage,
            double validationPercentage,
            double testPercentage
    ) {
        Preconditions.ensureTrue(
                trainingPercentage + testPercentage + validationPercentage == 1.0,
                "Split percents must add up to 1.0, currently "
                + trainingPercentage + testPercentage + validationPercentage
        );
        final List<DataSet<X, Y>> split = this.randomSplit(
                random,
                trainingPercentage,
                validationPercentage
        );

        assert split.size() == 3;
        return new TrainValidationTestSplit<>(
                split.getFirst(),
                split.get(1),
                split.getLast()
        );
    }

    default List<DataSet<X, Y>> randomSplit(
            RandomSource random,
            int... splitSizes
    ) {
        Preconditions.ensureTrue(
                Arrays.stream(splitSizes).allMatch(s -> 0 <= s
                                                        && s
                                                           <= this.size()),
                "Given split sizes "
                + Arrays.toString(splitSizes)
                + " contains a size not in [0, " + this.size() + "]"
        );
        Preconditions.ensureTrue(
                Arrays.stream(splitSizes).sum() <= this.size(),
                "Given split percentages sum to "
                + Arrays.stream(splitSizes).sum()
                + " which is more than the data size: "
                + this.size()
        );
        final List<Integer> indices = IntStream.range(
                0,
                this.size()
        ).boxed().collect(
                Collectors.toCollection(ArrayList::new)
        );
        random.shuffleInPlace(indices);
        final Mutable<Integer> start = Mutable.of(0);

        return IntStream.concat(
                        Arrays.stream(splitSizes),
                        IntStream.of(this.size() - Arrays.stream(splitSizes).sum())
                )
                .mapToObj(size -> indices.subList(
                        start.get(),
                        start.update(s -> s + size).get()
                ))
                .map(splits -> splits.stream().map(i -> data().get(i)))
                .map(stream -> DataSet.of(stream.toList()))
                .toList();
    }
}

record DataSetImpl<X, Y>(
        List<DataPoint<X, Y>> data
) implements DataSet<X, Y> {}
