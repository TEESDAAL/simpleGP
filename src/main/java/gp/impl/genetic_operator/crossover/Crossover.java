package gp.impl.genetic_operator.crossover;

import gp.core.individual.Individual;
import gp.impl.genetic_operator.BinaryGeneticOperator;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.Terminal;
import gp.impl.individual.tree.tree_utils.Context;
import gp.impl.individual.tree.tree_utils.Path;
import gp.impl.individual.tree.tree_utils.TreeVisitor;
import gp.impl.individual.tree.tree_utils.Zipper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.Repeat;
import util.random.RandomSource;
import util.sequence.impls.Duo;

import java.util.Objects;
import java.util.Optional;

import static util.Utils.boolToInt;


public abstract class Crossover<
        T, Out,
        P extends Individual<T, Out>,
        I extends Individual<T, Out>,
        Self extends Crossover<T, Out, P, I, Self>
> extends BinaryGeneticOperator<
        P,
        Node<T, Out, ?>,
        Node<T, Out, ?>,
        I,
        Self
> {
    private static final Logger LOGGER = LoggerFactory.getLogger(
            Crossover.class
    );
    private final int maxDepth;
    private final int maxTries;
    private final ProbabilisticValidNodeCounter<T> counter;
    private final RandomSource random;

    public Crossover(
            MaxTries maxTries,
            MaxDepth maxDepth,
            ProbabilisticValidNodeCounter<T> counter,
            RandomSource random
    ) {
        this.maxDepth = maxDepth.maxDepth();
        this.maxTries = maxTries.maxTries();
        this.counter = Objects.requireNonNull(counter, "counter");
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public final Duo<Node<T, Out, ?>> produceUntracked(
            Node<T, Out, ?> parentA,
            Node<T, Out, ?> parentB
    ) {
        return Repeat.untilSuccess(
                maxTries,
                _ -> crossoverNodes(
                        random,
                        counter,
                        maxDepth,
                        parentA,
                        parentB
                )
        ).orElseGet(() -> {
            logMaxAttemptsReached(parentA, parentB, maxTries);
            return onFailure(parentA, parentB);
        });
    }

    static <T, Out> Optional<Duo<Node<T, Out, ?>>> crossoverNodes(
            RandomSource random,
            ProbabilisticValidNodeCounter<T> validNodeCounter,
            int maxDepth,
            Node<T, Out, ?> parent1,
            Node<T, Out, ?> parent2
    ) {
        return sampleValidCrossoverPoints(
                random,
                validNodeCounter,
                maxDepth,
                parent1,
                parent2
        ).flatMap(
                zippers -> zippers.reduce(
                        (z1, z2) -> CrossoverUtils.swapSubtrees(
                                z1,
                                z2,
                                parent1.returnType(),
                                parent2.returnType()
                        )
                )
        );
    }

    private static <T> Optional<Duo<Zipper<T, ?>>> sampleValidCrossoverPoints(
            RandomSource random,
            ProbabilisticValidNodeCounter<T> validNodeCounter,
            int maxDepth,
            Node<T, ?, ?> parent1,
            Node<T, ?, ?> parent2
    ) {
        final Optional<
                PathToNode
        > optionalFirstCrossoverPoint = CrossoverUtils.samplePathToRandomMutationPoint(
                random,
                parent1,
                validNodeCounter.chooseSampler()
        );

        if (optionalFirstCrossoverPoint.isEmpty()) {
            return Optional.empty();
        }

        final PathToNode pathToFirstCrossoverPoint = optionalFirstCrossoverPoint.get();

        final Zipper<T, ?> firstCrossoverPoint = Zipper.fromPathOrThrow(
                parent1,
                pathToFirstCrossoverPoint
        );

        final var secondCounter = validNodeCounter.chooseSampler();
        final Optional<
                PathToNode
        > secondCrossOverPoint = CrossoverUtils.samplePathToRandomMutationPoint(
                random,
                parent2,
                new ValidNodeCounter<>() {
                    @Override
                    public int numValidNodes(
                            Context<T> context,
                            Node<T, ?, ?> node
                    ) {
                        return countValidNodes(context, node);
                    }

                    private <R> int countValidNodes(
                            Context<T> context,
                            Node<T, R, ?> node
                    ) {
                        return node.visit(new TreeVisitor<>() {
                            @Override
                            public Integer terminal(Terminal<T, R> term) {
                                return boolToInt(isValidNode(context, node));
                            }

                            @Override
                            public Integer nonTerminal(NonTerminal<T, R, ?> nonTerm) {
                                return boolToInt(isValidNode(context, node))
                                       + nonTerm.children()
                                               .enumerate((i, n) -> countValidNodes(
                                                       new Path<>(nonTerm, i, context),
                                                       n
                                               ))
                                               .fold(0, Integer::sum);
                            }
                        });
                    }

                    @Override
                    public boolean isValidNode(
                            Context<T> context,
                            Node<T, ?, ?> node
                    ) {
                        final int depthOfLeftChild = node.depth()
                                                     + firstCrossoverPoint
                                                             .context().depthInTree();
                        final int depthOfRightChild =
                                firstCrossoverPoint.focus().depth()
                                + context.depthInTree();

                        return secondCounter.isValidNode(
                                context,
                                node
                        ) && CrossoverUtils.isValidSwap(
                                node,
                                firstCrossoverPoint.focus(),
                                firstCrossoverPoint.context()
                        ) && CrossoverUtils.isValidSwap(
                                firstCrossoverPoint.focus(),
                                node,
                                context
                        ) && depthOfLeftChild <= maxDepth
                          && depthOfRightChild <= maxDepth;
                    }
                }
        );

        return secondCrossOverPoint.map(path -> Duo.of(
                firstCrossoverPoint,
                Zipper.fromPathOrThrow(parent2, path)
        ));
    }


    protected Duo<Node<T, Out, ?>> onFailure(
            Node<T, Out, ?> parent1,
            Node<T, Out, ?> parent2
    ) {
        throw new RuntimeException(
                "Failed to crossover:\n"
                + parent1
                +"\n with \n"
                + parent2
        );
    }

    private static void logMaxAttemptsReached(
            Node<?, ?, ?> parent1,
            Node<?, ?, ?> parent2,
            int maxTries
    ) {
        LOGGER.atDebug().log(
                """
                        Max attempts reached when trying to crossover:
                        PARENT 1: {}
                        PARENT 2: {}
                        Tried {} times""",
                parent1, parent2, maxTries
        );
    }

    @Override
    public String toString() {
        return "Crossover["
               + "maxDepth=" + maxDepth + ", "
               + "maxTries=" + maxTries + ", "
               + "counter=" + counter + "]";
    }
}
