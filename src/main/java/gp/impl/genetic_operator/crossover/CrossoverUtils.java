package gp.impl.genetic_operator.crossover;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.Terminal;
import gp.impl.individual.tree.tree_utils.Context;
import gp.impl.individual.tree.tree_utils.Path;
import gp.impl.individual.tree.tree_utils.Root;
import gp.impl.individual.tree.tree_utils.TreeVisitorUnknownReturnType;
import gp.impl.individual.tree.tree_utils.Zipper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.OptionUtils;
import util.random.RandomSource;
import util.sequence.impls.Duo;

import java.util.ArrayList;
import java.util.Optional;

import static util.Utils.boolToInt;

public enum CrossoverUtils {;
    private static final Logger LOGGER = LoggerFactory.getLogger(CrossoverUtils.class);
    public static <T> Optional<Zipper<T, ?>> sampleZipperAtRandomMutationPoint(
            RandomSource randomSource,
            Node<T, ?, ?> parent,
            ValidNodeCounter<T> validNodeCounter
    ) {
       return samplePathToRandomMutationPoint(randomSource, parent, validNodeCounter)
               .map(path -> Zipper.fromPathOrThrow(parent, path));
    }

    public static <T> Optional<PathToNode> samplePathToRandomMutationPoint(
            RandomSource random,
            Node<T, ?, ?> parent,
            ValidNodeCounter<T> validNodeCounter
    ) {
        final int numValidNodes = validNodeCounter.numValidNodes(
                Context.root(),
                parent
        );
        if (numValidNodes == 0) {
            LOGGER.atDebug().addArgument(parent)
                    .addArgument(validNodeCounter)
                    .log(
                            "There are no valid nodes for crossover in the node :{}"
                            + "\n for the validNodeIdentifier: {}"
                    );
            return Optional.empty();
        }

        return recursivelyBuildPathToCrossoverPoint(
                Context.root(),
                random.nextInt(0, numValidNodes),
                new ArrayList<>(),
                parent,
                validNodeCounter
        ).map(PathToNode::new);
    }

     static <T> Optional<ArrayList<Integer>> recursivelyBuildPathToCrossoverPoint(
            Context<T> context,
            int desiredIndexInTree,
            ArrayList<Integer> path,
            Node<T, ?, ?> node,
            ValidNodeCounter<T> validNodeCounter
    ) {
        final int validCounts = validNodeCounter.numValidNodes(
                context,
                node
        );
        if (validCounts == 0 || desiredIndexInTree >= validCounts) {
            return Optional.empty();
        }

        final boolean rootIsValid = validNodeCounter.isValidNode(
                context,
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
                        context,
                        nonTerminal,
                        desiredIndexInTree - boolToInt(rootIsValid),
                        validNodeCounter,
                        path
                );
            }
        });
    }

     private static <T> Optional<ArrayList<Integer>> getPathFromNonTerminal(
            Context<T> context,
            NonTerminal<T, ?, ?> nonTerminal,
            int desiredIndexInTree,
            ValidNodeCounter<T> validNodeCounter,
            ArrayList<Integer> path
    ) {
        int newIndex = desiredIndexInTree;

        for (int i = 0; i < nonTerminal.children().size(); i++) {
            final Node<T, ?, ?> child = nonTerminal.children().getOrThrow(i);
            final Context<T> childContext = Context.path(nonTerminal, i, context);

            final int validNodesInChild = validNodeCounter.numValidNodes(
                    childContext,
                    child
            );
            if (validNodesInChild > newIndex) {
                path.add(i);
                return recursivelyBuildPathToCrossoverPoint(
                        childContext,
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

    public static <T> boolean isValidSwap(
            Node<T, ?, ?> node,
            Node<T, ?, ?> swapInto,
            Context<T> context
    ) {
        return switch (context) {
            case Root<T> _ -> node.returnType().isSubtypeOf(
                    swapInto.returnType()
            );
            case Path<T> p -> node.returnType().isSubtypeOf(
                    p.parent().inputTypes().getOrThrow(p.indexInParent())
            );
        };
    }

    public static <T, Out> Optional<Duo<Node<T, Out, ?>>> swapSubtrees(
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
}
