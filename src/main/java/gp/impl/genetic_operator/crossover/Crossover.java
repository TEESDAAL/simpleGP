package gp.impl.genetic_operator.crossover;

import com.google.common.reflect.TypeToken;
import gp.core.individual.Individual;
import gp.impl.genetic_operator.BinaryGeneticOperator;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.Terminal;
import gp.impl.individual.tree.tree_utils.CommonVisitors;
import gp.impl.individual.tree.tree_utils.Path;
import gp.impl.individual.tree.tree_utils.Root;
import gp.impl.individual.tree.tree_utils.TreeVisitorUnknownReturnType;
import gp.impl.individual.tree.tree_utils.Zipper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.OptionUtils;
import util.Preconditions;
import util.Repeat;
import util.random.RandomSource;
import util.sequence.impls.Duo;

import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;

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
            Crossover.class);
    private final int maxDepth;
    private final int maxTries;
    private final ValidNodeCounter<T> counter;
    private final RandomSource random;

    public Crossover(
            int maxTries,
            int maxDepth,
            ValidNodeCounter<T> counter,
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

    public ValidNodeCounter<T> validNodeIdentifier() {
        return CommonNodeCounts.allValid();
    }

    @Override
    public final Duo<Node<T, Out, ?>> produceUntracked(
            Node<T, Out, ?> parent1,
            Node<T, Out, ?> parent2
    ) {
        return Repeat.untilSuccess(
                maxTries,
                _ -> crossoverNodes(
                        random,
                        counter,
                        maxDepth,
                        parent1,
                        parent2
                )
        ).orElseGet(() -> {
            logMaxAttemptsReached(parent1, parent2, maxTries);
            return onFailure(parent1, parent2);
        });
    }

    static <T, Out> Optional<Duo<Node<T, Out, ?>>> crossoverNodes(
            RandomSource random,
            ValidNodeCounter<T> validNodeCounter,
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
                        (z1, z2) -> swapSubtrees(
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
            ValidNodeCounter<T> validNodeCounter,
            int maxDepth,
            Node<T, ?, ?> parent1,
            Node<T, ?, ?> parent2
    ) {
        final Optional<
                PathToNode
        > optionalFirstCrossoverPoint = samplePathToRandomMutationPoint(
                random,
                parent1,
                validNodeCounter
        );

        if (optionalFirstCrossoverPoint.isEmpty()) {
            return Optional.empty();
        }

        final PathToNode pathToFirstCrossoverPoint = optionalFirstCrossoverPoint.get();

        final Zipper<T, ?> firstCrossoverPoint = Zipper.fromPathOrThrow(
                parent1,
                pathToFirstCrossoverPoint
        );

        final int depthOfFirstNodeToRoot = pathToFirstCrossoverPoint.path().size();

        final Optional<PathToNode> secondCrossOverPoint = samplePathToRandomMutationPoint(
                random,
                parent2,
                new ValidNodeCounter<>() {

                    @Override
                    public int numValidNodes(
                            int depthToRoot,
                            Node<T, ?, ?> node
                    ) {
                        return countValidNodes(depthToRoot, node);
                    }

                    private int countValidNodes(
                            int depth,
                            Node<T, ?, ?> node
                    ) {
                        final int validNodesInChild = node.visit(
                                        CommonVisitors.children())
                                .stream()
                                .flatMapToInt(
                                        s -> s.stream().mapToInt(
                                                child -> countValidNodes(
                                                        depth + 1,
                                                        child
                                                )
                                        )
                                )
                                .sum();

                        return boolToInt(isValidNode(depth, node))
                               + validNodesInChild;
                    }

                    @Override
                    public boolean isValidNode(
                            int depthInParent,
                            Node<T, ?, ?> node
                    ) {
                        final int depthOfLeftChild =
                                node.depth() + depthOfFirstNodeToRoot;
                        final int depthOfRightChild =
                                firstCrossoverPoint.focus().depth() + depthInParent;

                        return validNodeCounter.isValidNode(
                                depthInParent,
                                node
                        ) && Crossover.isValidSwap(
                                node,
                                firstCrossoverPoint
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

    static <T> boolean isValidSwap(
            Node<T, ?, ?> node,
            Zipper<T, ?> firstCrossoverPoint
    ) {
        return switch (firstCrossoverPoint.context()) {
            case Root<T> _ -> node.returnType().isSubtypeOf(
                    firstCrossoverPoint.focus().returnType());
            case Path<T> p -> node.returnType().isSubtypeOf(
                    p.parent().inputTypes().getOrThrow(p.index())
            );
        };
    }

    public static <T> Optional<PathToNode> samplePathToRandomMutationPoint(
            RandomSource random,
            Node<T, ?, ?> parent,
            ValidNodeCounter<T> validNodeCounter
    ) {
        final int numValidNodes = validNodeCounter.numValidNodes(
                0,
                parent
        );
        if (numValidNodes == 0) {
            LOGGER.atWarn().addArgument(parent)
                    .addArgument(validNodeCounter)
                    .log(
                            "There are no valid nodes for crossover in the node :{}"
                            + "\n for the validNodeIdentifier: {}"
                    );
            return Optional.empty();
        }
        return recursivelySelectCrossoverPoint(
                0,
                random.nextInt(
                        0,
                        validNodeCounter.numValidNodes(
                                0,
                                parent
                        )
                ),
                new ArrayList<>(),
                parent,
                validNodeCounter
        ).map(PathToNode::new);
    }


    static <T> Optional<ArrayList<Integer>> recursivelySelectCrossoverPoint(
            int depthToRoot,
            int desiredIndexInTree,
            ArrayList<Integer> path,
            Node<T, ?, ?> node,
            ValidNodeCounter<T> validNodeCounter
    ) {
        final int validCounts = validNodeCounter.numValidNodes(
                depthToRoot,
                node
        );
        if (validCounts == 0 || desiredIndexInTree > validCounts) {
            return Optional.empty();
        }

        final boolean rootIsValid = validNodeCounter.isValidNode(
                depthToRoot,
                node
        );

        if (desiredIndexInTree == 0 && rootIsValid) {
            return Optional.of(path);
        }


        return node.visit(new TreeVisitorUnknownReturnType<>() {
            @Override
            public Optional<ArrayList<Integer>> terminal(Terminal<T, ?> terminal) {
                throw new IllegalStateException(
                        "Reached a terminal with nodes still to select,"
                        + " should be impossible"
                );
            }

            @Override
            public Optional<ArrayList<Integer>> nonTerminal(
                    NonTerminal<T, ?, ?> nonTerminal
            ) {
                return getPathFromNonTerminal(
                        depthToRoot,
                        nonTerminal,
                        desiredIndexInTree - boolToInt(rootIsValid),
                        validNodeCounter,
                        path
                );
            }
        });
    }

    static int boolToInt(boolean b) {
        if (b) {
            return 1;
        }
        return 0;
    }

    private static <T> Optional<ArrayList<Integer>> getPathFromNonTerminal(
            int depthInParent,
            NonTerminal<T, ?, ?> nonTerminal,
            int desiredIndexInTree,
            ValidNodeCounter<T> validNodeCounter,
            ArrayList<Integer> path
    ) {
        int newIndex = desiredIndexInTree;

        for (int i = 0; i < nonTerminal.children().size(); i++) {
            final Node<T, ?, ?> child = nonTerminal.children().getOrThrow(
                    i);
            final int validNodesInChild = validNodeCounter.numValidNodes(
                    depthInParent,
                    child
            );
            if (validNodesInChild > newIndex) {
                path.add(i);
                return recursivelySelectCrossoverPoint(
                        depthInParent + 1,
                        newIndex,
                        path,
                        child,
                        validNodeCounter
                );
            }
            newIndex -= validNodesInChild;
        }
        throw new IllegalStateException("Ran out of nodes in tree");
    }

    static <T, Out> Optional<Duo<Node<T, Out, ?>>> swapSubtrees(
            Zipper<T, ?> point1,
            Zipper<T, ?> point2,
            TypeToken<Out> parent1ReturnType,
            TypeToken<Out> parent2ReturnType
    ) {
        return OptionUtils.and(
                getChildFromCrossover(
                        point1,
                        point2,
                        parent1ReturnType
                ),
                () -> getChildFromCrossover(
                        point2,
                        point1,
                        parent2ReturnType
                ),
                Duo::of
        );
    }

    private static <T, Out> Optional<Node<T, Out, ?>> getChildFromCrossover(
            Zipper<T, ?> point1,
            Zipper<T, ?> point2,
            TypeToken<Out> returnType
    ) {
        return point1.replace(point2.focus())
                .flatMap(z -> z.rebuild(returnType));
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
        return "Crossover["
               + "maxDepth=" + maxDepth + ", "
               + "maxTries=" + maxTries + ", "
               + "counter=" + counter + "]";
    }
}
