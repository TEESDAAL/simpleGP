package gp.impl.genetic_operator.crossover;

import gp.core.individual.Individual;
import gp.impl.genetic_operator.BinaryGeneticOperator;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.tree_utils.Zipper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.OptionUtils;
import util.Preconditions;
import util.Repeat;
import util.random.RandomSource;
import util.sequence.impls.Duo;

import java.util.Objects;
import java.util.Optional;

public abstract class ECJCrossover<
        T, Out,
        P extends Individual<T, Out>,
        I extends Individual<T, Out>,
        Self extends ECJCrossover<T, Out, P, I, Self>
> extends BinaryGeneticOperator<
        P,
        Node<T, Out, ?>,
        Node<T, Out, ?>,
        I,
        Self
> {
    private static final Logger LOGGER = LoggerFactory.getLogger(ECJCrossover.class);

    private final int maxDepth;
    private final int maxTries;
    private final ProbabilisticValidNodeCounter<T> counter;
    private final RandomSource random;

    public ECJCrossover(
            int maxTries,
            int maxDepth,
            ProbabilisticValidNodeCounter<T> counter,
            RandomSource random
    ) {
        Preconditions.ensureTrue(
                maxDepth >= 1,
                "The max Depth has to include at least 1 node."
        );
        Preconditions.ensureTrue(
                maxTries >= 1,
                "We must be able to try to produce an individual at least 1 time."
        );
        this.maxDepth = maxDepth;
        this.maxTries = maxTries;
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
                _ -> ECJCrossover.crossoverNodes(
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
        return ECJCrossover.sampleValidCrossoverPoints(
                random,
                validNodeCounter,
                maxDepth,
                parent1,
                parent2
        ).flatMap(
                zippers -> zippers.reduce(
                        (z1, z2) -> Crossover.swapSubtrees(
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
        > pathToFirstCrossoverPoint = Crossover.samplePathToRandomMutationPoint(
                random,
                parent1,
                validNodeCounter.chooseSampler()
        );

        final Optional<
                PathToNode
        > pathToSecondCrossoverPoint = Crossover.samplePathToRandomMutationPoint(
                random,
                parent2,
                validNodeCounter.chooseSampler()
        );
        return OptionUtils.<Zipper<T, ?>, Zipper<T, ?>, Optional<Duo<Zipper<T,?>>>>and(
                pathToFirstCrossoverPoint.map(
                        path -> Zipper.fromPathOrThrow(parent1, path)
                ),
                () -> pathToSecondCrossoverPoint.map(
                        path -> Zipper.fromPathOrThrow(parent2, path)
                ),
                (crossoverPointFromA, crossoverPointFromB) -> {
                    if (!crossoverIsValid(
                            crossoverPointFromA,
                            crossoverPointFromB,
                            maxDepth
                    )) {
                        return Optional.empty();
                    }
                    return Optional.of(Duo.of(
                            crossoverPointFromA,
                            crossoverPointFromB
                    ));
                }
        ).flatMap(children -> children);
    }

    static <T> boolean crossoverIsValid(
            Zipper<T, ?> firstCrossoverPoint,
            Zipper<T, ?> secondCrossoverPoint,
            int maxDepth
    ) {
        final int depthOfLeftChild = firstCrossoverPoint.context().depthInTree();
        final int depthOfRightChild = secondCrossoverPoint.context().depthInTree();
        return Crossover.isValidSwap(
                secondCrossoverPoint.focus(),
                firstCrossoverPoint.focus(),
                firstCrossoverPoint.context()
        ) && Crossover.isValidSwap(
                firstCrossoverPoint.focus(),
                secondCrossoverPoint.focus(),
                secondCrossoverPoint.context()
        ) && depthOfLeftChild <= maxDepth
          && depthOfRightChild <= maxDepth;
    }

    protected Duo<Node<T, Out, ?>> onFailure(
            Node<T, Out, ?> parent1,
            Node<T, Out, ?> parent2
    ) {
        return Duo.of(parent1, parent2);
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
        return "ECJCrossover["
               + "maxDepth=" + maxDepth + ", "
               + "maxTries=" + maxTries + ", "
               + "counter=" + counter + "]";
    }
}
