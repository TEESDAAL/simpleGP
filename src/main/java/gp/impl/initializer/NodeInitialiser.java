package gp.impl.initializer;

import com.google.common.reflect.TypeToken;
import gp.core.initializer.IndividualCreationException;
import gp.core.initializer.TreeConstructor;
import gp.core.primitive_set.PrimitiveSet;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.genetic_operator.unit.PopulationSize;
import gp.impl.individual.tree.Node;
import util.Preconditions;
import util.Repeat;
import util.random.RandomSource;

import java.util.Map;
import java.util.function.IntPredicate;

/**
 * Base implementation of tree constructor using configurable
 * termination criteria.
 *
 * @param <T>             The terminal input type
 * @param <R>             The return type
 * @param random          The random number generator
 * @param primitiveSet    The set of terminals and non-terminals
 * @param shouldTerminate Predicate to determine termination
 * @param populationSize  The population size to create
 * @param maxTries        Maximum attempts to create an individual
 * @param maxDepth        Maximum tree depth
 * @param returnType      The return type class
 */
public record NodeInitialiser<T, R>(
        RandomSource random,
        PrimitiveSet<T> primitiveSet,
        IntPredicate shouldTerminate,
        @Override
        PopulationSize populationSize,
        MaxTries maxTries,
        MaxDepth maxDepth,
        TypeToken<R> returnType
) implements TreeConstructor<T, R> {

    /**
     * Creates a BaseInitializer with the given parameters.
     *
     * @throws IllegalArgumentException if the populationSize, or maxTries
     *                                  is negative, or if maxDepth is negative,
     *                                  or if any parameter is null
     */
    public NodeInitialiser {
        Preconditions.ensureAllNonNull(
                Map.of(
                        "RandomSource", random,
                        "PrimitiveSet", primitiveSet,
                        "Termination Function", shouldTerminate,
                        "Return Type", returnType,
                        "Population Size", populationSize,
                        "Max tries", maxTries,
                        "MaxDepth", maxDepth
                )
        );
    }


    /**
     * Creates an initializer with full method (terminates at max depth).
     *
     * @param <T>            The terminal type
     * @param <R>            The return type
     * @param random         The random generator
     * @param primitiveSet   The set of terminals and non-terminals
     * @param populationSize The population size
     * @param maxTries       Maximum creation attempts
     * @param maxDepth       Maximum tree depth
     * @param returnType     The return type class
     * @return A new initializer using the full method
     */
    static <T, R> NodeInitialiser<T, R> full(
            RandomSource random,
            PrimitiveSet<T> primitiveSet,
            PopulationSize populationSize,
            MaxTries maxTries,
            MaxDepth maxDepth,
            TypeToken<R> returnType
    ) {
        final int unwrappedMaxDepth = maxDepth.maxDepth();
        return new NodeInitialiser<>(
                random, primitiveSet,
                depth -> depth + 1 >= unwrappedMaxDepth,
                populationSize, maxTries, maxDepth,
                returnType
        );
    }

    /**
     * Creates an initializer with grow method (probabilistic termination).
     *
     * @param <T>            The terminal type
     * @param <R>            The return type
     * @param random         The random generator
     * @param primitiveSet   The set of terminals and non-terminals
     * @param populationSize The population size
     * @param maxTries       Maximum creation attempts
     * @param maxDepth       Maximum tree depth
     * @param returnType     The return type class
     * @return A new initializer using the Grow method
     */
    public static <T, R> NodeInitialiser<T, R> grow(
            RandomSource random,
            PrimitiveSet<T> primitiveSet,
            PopulationSize populationSize,
            MaxTries maxTries,
            MaxDepth maxDepth,
            TypeToken<R> returnType
    ) {
        final double probabilityOfSamplingTerminal
                = primitiveSet.numTerminals() / (double) primitiveSet.size();
        final int unwrapedMaxDepth = maxDepth.maxDepth();
        return new NodeInitialiser<>(
                random, primitiveSet,
                depth -> depth >= unwrapedMaxDepth
                         || random.nextDouble()
                            < probabilityOfSamplingTerminal,
                populationSize, maxTries, maxDepth,
                returnType
        );
    }

    @Override
    public boolean shouldTerminate(int depth) {
        return shouldTerminate.test(depth);
    }

    /**
     * Creates an individual by recursively constructing a tree.
     *
     * @return The created individual
     * @throws IndividualCreationException if creation fails after
     * {@link #maxTries} attempts
     */
    @Override
    public Node<T, R, ?> createIndividual() throws IndividualCreationException {
        return Repeat.untilSuccess(
                maxTries.maxTries(),
                _ -> this.recursivelyConstructIndividual(
                        0,
                        returnType
                )
        ).orElseThrow(() -> new IndividualCreationException(
                "Failed to create an individual after "
                + maxTries
                + " attempts."
                + "\n Check that this is possible with the given"
                + " terminals & non-terminals"
                + "\n NON-TERMINALS: " + primitiveSet.nonTerminals()
                + "\n TERMINALS: " + primitiveSet.terminals()
        ));
    }

    @Override
    public boolean shouldParallelize() {
        return true;
    }
}
