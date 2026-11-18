package gp.impl.genetic_operator.crossover;

import gp.impl.individual.tree.Node;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import util.random.RandomSource;
import util.sequence.impls.Duo;

import java.util.Optional;

import static gp.impl.genetic_operator.crossover.Crossover.boolToInt;
import static gp.impl.genetic_operator.crossover.CrossoverTestUtilities.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class CrossoverTests {
    @Nested
    class PropertyTests {
        private static final int REPETITIONS = 1_000;

        @RepeatedTest(value = REPETITIONS)
        @DisplayName("Offspring produced by crossover must never exceed the maxDepth")
        void offspringNeverExceedMaxDepth(RepetitionInfo testInfo) {
            final int maxDepth = 10;
            final int seed = testInfo.getCurrentRepetition();
            final Optional<Duo<Node<Void, Integer, ?>>> children = Crossover.crossoverNodes(
                    RandomSource.of(seed),
                    CommonNodeCounts.allValid(),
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
                    CommonNodeCounts.allValid(),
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
                    CommonNodeCounts.onlyTerminals(),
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
                    new ValidNodeCounter<>() {
                        @Override
                        public int numValidNodes(
                                int depthInParent,
                                Node<Void, ?, ?> node
                        ) {
                            return boolToInt(depthInParent == 0);
                        }

                        @Override
                        public boolean isValidNode(
                                int depthInParent,
                                Node<Void, ?, ?> node
                        ) {
                            return depthInParent == 0;
                        }
                    },
                    Math.max(left.depth(), right.depth()),
                    left,
                    right
            ).orElseThrow(
                    () -> new AssertionError(
                            "Two compatible single-terminal parents gave no offspring"
                    )
            );

            assertEquals(Duo.of(right, left), children);
        }
    }
}
