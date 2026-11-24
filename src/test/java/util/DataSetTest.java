package util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import util.dataset.DataSet;
import util.random.RandomSource;
import util.stream_util.Product;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DataSetTest {
    @Nested
    class PropertyTests {
        static final int REPEATS = 500;
        static List<Integer> range(int start, int end) {
            return IntStream.range(start, end).boxed().toList();
        }
        @RepeatedTest(REPEATS)
        @DisplayName("Splitting a dataset should not duplicate elements.")
        public void testRandomSplitDoesNotRepeatElements(RepetitionInfo testInfo) {
            final RandomSource random = RandomSource.of(testInfo.getCurrentRepetition());

            final int uniqueElements = DataSet.of(Product.of(
                    range(0, 10),
                    range(0, 10),
                    DataPoint::of
            ).toList())
                    .randomSplit(random, 0.4, 0.3, 0.3)
                   .stream()
                   .flatMap(DataSet::stream)
                   .collect(Collectors.toSet())
                   .size();
            assertEquals(100, uniqueElements);
        }
        @RepeatedTest(REPEATS)
        @DisplayName("Splitting a Dataset should not cause any elements to be lost.")
        public void testRandomSplitDoesNotLoseElements(RepetitionInfo testInfo) {
            final RandomSource random = RandomSource.of(testInfo.getCurrentRepetition());

            assertEquals(
                    100,
                    DataSet.of(Product.of(
                            range(0, 10),
                            range(0, 10),
                            DataPoint::of
                    ).toList())
                           .randomSplit(random, 0.4, 0.3, 0.3)
                           .stream()
                           .mapToInt(DataSet::size).sum()
            );
        }

    }
}
