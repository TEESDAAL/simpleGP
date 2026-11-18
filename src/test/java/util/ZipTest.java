package util;

import util.stream_util.StreamZipper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ZipTest {
    @Test
    public void zip() {
        assertEquals(
                List.of(
                        5,
                        1 + 6,
                        2 + 7,
                        3 + 8,
                        4 + 9
                ),
                StreamZipper.zipOrThrow(
                        IntStream.range(0, 5).boxed(),
                        IntStream.range(5, 10).boxed(),
                        Integer::sum
                ).toList()
        );
    }

    @Test
    public void zipUnequalLengths() {
        assertEquals(
                List.of(5, 7, 9),
                StreamZipper.zipToSmallest(
                        IntStream.range(0, 5).boxed(),
                        IntStream.range(5, 8).boxed(),
                        Integer::sum
                ).toList()
        );
    }

    @Test
    public void testParallelZip() {
        assertEquals(
                List.of(
                        5,
                        1 + 6,
                        2 + 7,
                        3 + 8,
                        4 + 9
                ),
                StreamZipper.zipOrThrow(
                        IntStream.range(0, 5).boxed().parallel(),
                        IntStream.range(5, 10).boxed().parallel(),
                        Integer::sum
                ).parallel().toList()
        );
    }
}
