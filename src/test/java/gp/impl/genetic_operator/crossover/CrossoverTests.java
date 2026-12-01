package gp.impl.genetic_operator.crossover;

import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.tree_utils.Context;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import util.random.RandomSource;
import util.sequence.impls.Duo;
import util.stream_util.Product;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static gp.impl.genetic_operator.crossover.Crossover.boolToInt;
import static gp.impl.genetic_operator.crossover.CrossoverTestUtilities.grow;
import static gp.impl.genetic_operator.crossover.CrossoverTestUtilities.medium1;
import static gp.impl.genetic_operator.crossover.CrossoverTestUtilities.medium2;
import static gp.impl.genetic_operator.crossover.CrossoverTestUtilities.tiny1;
import static gp.impl.genetic_operator.crossover.CrossoverTestUtilities.tiny2;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class CrossoverTests {
    @Nested
    class PropertyTests {
        private static final int REPETITIONS = 1_000;
        private static <T> List<ValidNodeCounter<T>> allCounters() {
            return List.of(
                    CommonNodeCounts.allValid(),
                    CommonNodeCounts.onlyTerminals(),
                    CommonNodeCounts.excludeRoot(),
                    CommonNodeCounts.onlyNonTerminals()
            );
        }
        private static Stream<Arguments> fuzzTestedCounter() {
            return Product.of(
                    allCounters(),
                    IntStream.range(0, REPETITIONS).boxed().toList(),
                    Arguments::of
            );
        }

        @ParameterizedTest
        @MethodSource("fuzzTestedCounter")
        @DisplayName("Offspring produced by crossover must never exceed the maxDepth")
        void offspringNeverExceedMaxDepth(ValidNodeCounter<Void> counter, int seed) {
            final int maxDepth = 10;
            final Optional<Duo<Node<Void, Integer, ?>>> children = Crossover.crossoverNodes(
                    RandomSource.of(seed),
                    ProbabilisticValidNodeCounter.of(counter),
                    maxDepth,
                    medium1,
                    medium2
            );

            if (children.isPresent()) {
                for (final Node<Void, Integer, ?> child : children.get()) {
                    assertTrue(
                            child.depth() <= maxDepth,
                            "seed " + seed + " produced depth " + child.depth() + " > " + maxDepth
                    );
                }
            }
        }

        @RepeatedTest(REPETITIONS)
        @DisplayName("Crossover must not add or remove nodes")
        void crossoverConservesTotalNodeCount(RepetitionInfo testInfo) {
            final int seed = testInfo.getCurrentRepetition();
            final Optional<Duo<Node<Void, Integer, ?>>> children = Crossover.crossoverNodes(
                    RandomSource.of(seed),
                    ProbabilisticValidNodeCounter.of(CommonNodeCounts.allValid()),
                    10,
                    tiny1,
                    tiny2
            );

            children.ifPresent(nodes -> assertEquals(
                    tiny1.size() + tiny2.size(),
                    nodes.first().size() + nodes.second().size(),
                    "seed " + seed
            ));
        }

        @RepeatedTest(REPETITIONS)
        @DisplayName("Crossover which can only swap terminal nodes must not change the size of the trees.")
        void terminalOnlyCrossoverKeepsEachOffspringTheSizeOfItsParent(RepetitionInfo testInfo) {
            final int seed = testInfo.getCurrentRepetition();
            final Optional<Duo<Node<Void, Integer, ?>>> children = Crossover.crossoverNodes(
                    RandomSource.of(seed),
                    ProbabilisticValidNodeCounter.of(CommonNodeCounts.onlyTerminals()),
                    10,
                    medium1,
                    medium2
            );

            if (children.isPresent()) {
                assertEquals(medium1.size(), children.get().first().size(), "seed " + seed);
                assertEquals(medium2.size(), children.get().second().size(), "seed " + seed);
            }
        }

        @RepeatedTest(REPETITIONS)
        @DisplayName("Crossover at the root should simply swap the two nodes.")
        void testSwappingBothAtRootJustSwapsNodes(RepetitionInfo testInfo) {
            final RandomSource random = RandomSource.of(testInfo.getCurrentRepetition());
            final var left = grow(random, 10);
            final var right = grow(random, 10);

            final Duo<Node<Void, Integer, ?>> children = Crossover.crossoverNodes(
                    RandomSource.of(7),
                    ProbabilisticValidNodeCounter.of(new ValidNodeCounter<>() {
                        @Override
                        public int numValidNodes(
                                Context<Void> context,
                                Node<Void, ?, ?> node
                        ) {
                            return boolToInt(context.depthInTree() == 0);
                        }

                        @Override
                        public boolean isValidNode(
                                Context<Void> context,
                                Node<Void, ?, ?> node
                        ) {
                            return context.depthInTree() == 0;
                        }
                    }),
                    Math.max(left.depth(), right.depth()),
                    left,
                    right
            ).orElseThrow(
                    () -> new AssertionError(
                            "Two compatible nodes gave no offspring, should swap roots"
                    )
            );

            assertEquals(Duo.of(right, left), children);
        }
    }
}
