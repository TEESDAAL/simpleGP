package gp.impl.genetic_operator.mutation;

import com.google.common.reflect.TypeToken;
import gp.core.individual.Individual;
import gp.core.primitive_set.PrimitiveSet;
import gp.impl.genetic_operator.UnaryGeneticOperator;
import gp.impl.genetic_operator.crossover.CommonNodeCounts;
import gp.impl.genetic_operator.crossover.CrossoverUtils;
import gp.impl.genetic_operator.crossover.PathToNode;
import gp.impl.genetic_operator.crossover.ValidNodeCounter;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.genetic_operator.unit.PopulationSize;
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


/**
 * Subtree mutation operator that replaces a subtree
 * with a new randomly generated one.
 * If successful it will always produce a tree type compatible with the parent.
 */
public abstract class SubtreeMutation<
        T, Out,
        P extends Individual<T, Out>,
        I extends Individual<T, Out>,
        Self extends SubtreeMutation<T, Out, P, I, Self>
> extends UnaryGeneticOperator<
        P,
        Node<T, Out, ?>,
        Node<T, Out, ?>,
        I,
        Self
> {
    private static final Logger LOGGER = LoggerFactory.getLogger(SubtreeMutation.class);
    private final RandomSource random;
    private final PrimitiveSet<T> primitiveSet;
    private final int depthLimit;
    private final int attemptLimit;
    private final TypeToken<Out> rootReturnType;

    protected ValidNodeCounter<T> selectionMethod() {
        return CommonNodeCounts.allValid();
    }

    protected <R> Optional<Node<T, R, ?>> createSubtree(
            TypeToken<R> returnType,
            MaxDepth depthLimit
    ) {
        return NodeInitialiser.grow(
                random,
                primitiveSet,
                // population & maxTries are unused
                PopulationSize.of(1),
                MaxTries.of(1),
                depthLimit,
                returnType
        ).recursivelyConstructIndividual(0, returnType);
    }

    /**
     * @param random         The random number generator
     * @param primitiveSet   The set of terminals and non-terminals.
     * @param maxDepth       Maximum depth for generated subtrees
     * @param maxTries       Maximum attempts to generate a valid subtree
     * @param rootReturnType The type the tree is able to return.
     */
    public SubtreeMutation(
            RandomSource random,
            PrimitiveSet<T> primitiveSet,
            MaxDepth maxDepth,
            MaxTries maxTries,
            TypeToken<Out> rootReturnType
    ) {
        this.random = random;
        this.primitiveSet = primitiveSet;
        this.depthLimit = maxDepth.maxDepth();
        this.attemptLimit = maxTries.maxTries();
        this.rootReturnType = rootReturnType;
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
        > optionalPathToMutationPoint = CrossoverUtils.samplePathToRandomMutationPoint(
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
            case Root<T> _ -> rootReturnType;
            case Path<T> p ->
                    p.parent().inputTypes().getOrThrow(p.indexInParent());
        };

        return this.createSubtree(
                returnType,
                MaxDepth.of(depthLimit - depthOfSelectedNode)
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
