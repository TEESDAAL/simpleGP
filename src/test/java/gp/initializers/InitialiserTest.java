package gp.initializers;

import gp.core.primitive_set.PrimitiveSet;
import gp.core.primitive_set.PrimitiveSetBuilder;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.genetic_operator.unit.PopulationSize;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.initializer.Initialisers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import util.random.RandomSource;
import util.result.Result;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.ANY;
import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.DOUBLE;
import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.STR;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
                            PopulationSize.of(i),
                            MaxTries.of(100),
                            MaxDepth.of(7),
                            STR
                    ).initialize().individuals().size()
            );
        }
        System.out.println("Time taken: " + (System.currentTimeMillis() - startTime) + "ms");
    }

    @TestFactory
    @DisplayName("Full should always produce an Individual")
    Stream<DynamicContainer> testMaxDepth() {
        return IntStream.rangeClosed(2, 10).mapToObj(maxDepth -> {
            final var pop = Result.fromFunction(() -> Initialisers.full(
                    random,
                    primitiveSet,
                    PopulationSize.of(100),
                    MaxTries.of(100),
                    MaxDepth.of(maxDepth),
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
                        maxDepth, node.tree().depth(),
                        "Expected tree: " + node
                                + "\n to have a maxDepth of " + maxDepth
                                + ", got " + node.tree().depth()
                )
        );
    }
}
