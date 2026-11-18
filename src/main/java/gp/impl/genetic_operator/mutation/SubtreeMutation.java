package gp.impl.genetic_operator.mutation;

import com.google.common.reflect.TypeToken;
import gp.core.individual.Individual;
import gp.core.primitive_set.PrimitiveSet;
import gp.impl.genetic_operator.UnaryGeneticOperator;
import gp.impl.genetic_operator.crossover.CommonNodeCounts;
import gp.impl.genetic_operator.crossover.PathToNode;
import gp.impl.genetic_operator.crossover.ValidNodeCounter;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.tree_utils.Path;
import gp.impl.individual.tree.tree_utils.Root;
import gp.impl.individual.tree.tree_utils.Zipper;
import gp.impl.initializer.NodeInitialiser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.Repeat;
import util.random.RandomSource;
import util.sequence.impls.Solo;

import java.util.Optional;

import static gp.impl.genetic_operator.crossover.Crossover.samplePathToRandomMutationPoint;

/**
 * Subtree mutation operator that replaces a subtree
 * with a new randomly generated one. Guaranteed to
 *
 */
public abstract class SubtreeMutation<
        T, Out,
        P extends Individual<T, Out>,
        I extends Individual<T, Out>,
        Self extends SubtreeMutation<T, Out, P, I, Self>
        > extends UnaryGeneticOperator<
        T, Out,
        P,
        Node<T, Out, ?>,
        Node<T, Out, ?>,
        I,
        Self
        > {
    private static final Logger LOGGER = LoggerFactory.getLogger(
            SubtreeMutation.class);
    private final RandomSource random;
    private final PrimitiveSet<T> primitiveSet;
    private final int depthLimit;
    private final int attemptLimit;

    protected ValidNodeCounter<T> selectionMethod() {
        return CommonNodeCounts.allValid();
    }

    protected <R> Optional<Node<T, R, ?>> createSubtree(
            TypeToken<R> returnType,
            int depthLimit
    ) {
        return NodeInitialiser.grow(
                        random,
                        primitiveSet,
                        1,
                        1,
                        depthLimit,
                        returnType
                )
                .recursivelyConstructIndividual(0, returnType);
    }

    /**
     * @param random       The random number generator
     * @param primitiveSet The set of terminals and non-terminals.
     * @param depthLimit   Maximum depth for generated subtrees
     * @param attemptLimit Maximum attempts to generate a valid subtree
     */
    public SubtreeMutation(
            RandomSource random,
            PrimitiveSet<T> primitiveSet,
            int depthLimit,
            int attemptLimit
    ) {
        this.random = random;
        this.primitiveSet = primitiveSet;
        this.depthLimit = depthLimit;
        this.attemptLimit = attemptLimit;
    }


    /**
     * Applies the mutation operator to a node.
     *
     * @param root The root node to mutate
     * @return A mutated immutable copy of the tree
     */
    @Override
    public Solo<Node<T, Out, ?>> produceUntracked(
            final Node<T, Out, ?> root
    ) {
        return Repeat.untilSuccess(
                attemptLimit,
                _ -> attemptSubtreeMutation(
                        random,
                        depthLimit,
                        root
                )
        ).orElseGet(() -> {
            logMaxAttemptsReached(root, depthLimit, attemptLimit);
            return onFailure(root);
        });

    }

    private static void logMaxAttemptsReached(
            Node<?, ?, ?> node,
            int depthLimit,
            int attemptLimit
    ) {
        LOGGER.atWarn()
                .addArgument(node)
                .addArgument(attemptLimit)
                .addArgument(depthLimit)
                .log("""
                    NODE: {}
                    ATTEMPTS: {}
                    MAX_DEPTH: {}
                    """
                );
    }

    private Optional<Solo<Node<T, Out, ?>>> attemptSubtreeMutation(
            RandomSource random,
            int depthLimit,
            Node<T, Out, ?> root
    ) {
        final Optional<
                PathToNode
        > optionalPathToMutationPoint = samplePathToRandomMutationPoint(
                random,
                root,
                this.selectionMethod()
        );
        if (optionalPathToMutationPoint.isEmpty()) {
            return Optional.empty();
        }
        final PathToNode pathToMutationPoint = optionalPathToMutationPoint.get();
        final Zipper<T, ?> zipper = Zipper.fromPathOrThrow(
                root,
                pathToMutationPoint
        );

        final int depthOfSelectedNode = pathToMutationPoint.path().size();

        final TypeToken<?> returnType = switch (zipper.context()) {
            case Root<T> _ -> zipper.focus().returnType();
            case Path<T> p ->
                    p.parent().inputTypes().getOrThrow(p.index());
        };
        return this.createSubtree(
                returnType,
                depthLimit - depthOfSelectedNode
        ).map(
                subtree -> Solo.of(
                        zipper.replaceOrThrow(subtree)
                                .rebuildOrThrow(root.returnType())
                                .self()
                )
        );

    }


    protected Solo<Node<T, Out, ?>> onFailure(
            Node<T, Out, ?> immRoot
    ) {
        return Solo.of(immRoot);
    }

    public final PrimitiveSet<T> primitiveSet() {
        return primitiveSet;
    }

    public final int depthLimit() {
        return depthLimit;
    }

    public final int attemptLimit() {
        return attemptLimit;
    }

    @Override
    public String toString() {
        return "SubtreeMutation["
               + "primitiveSet=" + primitiveSet + ", "
               + "depthLimit=" + depthLimit + ", "
               + "attemptLimit=" + attemptLimit + ']';
    }
}
