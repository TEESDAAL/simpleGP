package gp.initializers;

import com.google.common.reflect.TypeToken;
import gp.core.initializer.IndividualCreationException;
import gp.core.primitive_set.PrimitiveSet;
import gp.core.primitive_set.PrimitiveSetBuilder;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.initializer.Initialisers;
import org.junit.jupiter.api.*;
import util.random.RandomSource;
import util.result.Result;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class InitialiserTest {
    public static final int ITERATIONS = 2_000;
    final int seed = 12;
    final RandomSource random = RandomSource.of(seed);
    public static final PrimitiveSet<Double> primitiveSet = PrimitiveSetBuilder.<Double>empty()
            .addUncachedTerminal("x", x -> x, DOUBLE)
            .addUncachedTerminal("square", x -> x * x, DOUBLE)
            .addNonTerminal("max", Math::max, DOUBLE, DOUBLE, DOUBLE)
            .addNonTerminal("min", Math::min, DOUBLE, DOUBLE, DOUBLE)
            .addNonTerminal("neg", x -> -x, DOUBLE, DOUBLE)
            .addNonTerminal("toStr", Object::toString, ANY, STR)
            .build();

    @Test
    public void testPopulationSizeCorrect() {
        final long startTime = System.currentTimeMillis();
        for (int i = 0; i < ITERATIONS; i++) {
            assertEquals(
                    i, Initialisers.full(
                            random,
                            primitiveSet,
                            i,
                            100,
                            7,
                            new TypeToken<String>() {
                            }
                    ).initialize().individuals().size()
            );
        }
        System.out.println("Time taken: " + (System.currentTimeMillis() - startTime) + "ms");
    }

    @Test
    public void testIllegalMaxDepth() {
        assertThrows(
                IllegalArgumentException.class,
                () -> Initialisers.grow(
                        random,
                        primitiveSet,
                        100,
                        100,
                        -1,
                        new TypeToken<String>() {
                        }
                ).initialize(),
                "-1 should be an invalid max depth"
        );
        assertThrows(
                IndividualCreationException.class,
                () -> Initialisers.grow(
                        random,
                        primitiveSet,
                        100,
                        100,
                        0,
                        new TypeToken<String>() {
                        }
                ).initialize(),
                "Should be able to construct a single-node tree"
        );
    }

    @TestFactory
    @DisplayName("Full should always produce an Individual")
    Stream<DynamicContainer> testMaxDepth() {
        return IntStream.rangeClosed(2, 10).mapToObj(maxDepth -> {
            final var pop = Result.fromFunction(() -> Initialisers.full(
                    random,
                    primitiveSet,
                    100,
                    100,
                    maxDepth,
                    STR
            ).initialize());
            return DynamicContainer.dynamicContainer(
                    "maxDepth = " + maxDepth,
                    IntStream.range(0, 100)
                            .mapToObj(i -> testDepthMatches(i, maxDepth, pop.get().get(i)))
            );
        }
        );
    }

    private DynamicTest testDepthMatches(int index, int maxDepth, SingleTreeIndividual<?, ?> node) {
        return DynamicTest.dynamicTest(
                "Individual " + index, () -> assertEquals(
                        node.tree().depth(), maxDepth,
                        "Expected tree: " + node
                                + "\n to have a maxDepth of " + maxDepth
                                + ", got " + node.tree().depth()
                )
        );
    }
}
