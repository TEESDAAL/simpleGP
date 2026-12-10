package gp.impl.initializer;

import com.google.common.reflect.TypeToken;
import gp.core.initializer.IndividualInitialiser;
import gp.core.primitive_set.PrimitiveSet;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.genetic_operator.unit.PopulationSize;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import util.random.RandomSource;

/**
 * A utility class which holds common initialisers.
 */
public enum Initialisers {;
    /**
     * Creates an initializer with grow method (probabilistic termination).
     * @param <T> The terminal type
     * @param <R> The return type
     * @param random The random generator
     * @param primitiveSet The set of terminals and non-terminals
     * @param populationSize The population size
     * @param maxTries Maximum creation attempts
     * @param maxDepth Maximum tree depth
     * @param returnType The return type class
     * @return A new initializer using the grow method
     */
    public static <T, R> IndividualInitialiser<SingleTreeIndividual<T, R>> grow(
            RandomSource random,
            PrimitiveSet<T> primitiveSet,
            PopulationSize populationSize,
            MaxTries maxTries,
            MaxDepth maxDepth,
            TypeToken<R> returnType
    ) {
        final var grow = NodeInitialiser.grow(
                random, primitiveSet,
                populationSize, maxTries, maxDepth,
                returnType
        );
        return grow.wrap(tree -> SingleTreeIndividual.of(tree, Lineage.progenitor(grow)));
    }

    /**
     * Creates an initializer with full method (terminates at max depth).
     * @param <T> The terminal type
     * @param <R> The return type
     * @param random The random generator
     * @param primitiveSet The set of terminals and non-terminals
     * @param populationSize The population size
     * @param maxTries Maximum creation attempts
     * @param maxDepth Maximum tree depth
     * @param returnType The return type class
     * @return A new initializer using the full method
     */
    public static <T, R> IndividualInitialiser<SingleTreeIndividual<T, R>> full(
            RandomSource random,
            PrimitiveSet<T> primitiveSet,
            PopulationSize populationSize,
            MaxTries maxTries,
            MaxDepth maxDepth,
            TypeToken<R> returnType
    ) {
        final var full = NodeInitialiser.full(
                random, primitiveSet,
                populationSize, maxTries, maxDepth,
                returnType
        );
        return full.wrap(tree -> SingleTreeIndividual.of(tree, Lineage.progenitor(full)));
    }

    /**
     * Creates an initializer with using ramped half-and-half.
     *
     * @param <T>            The terminal type
     * @param <R>            The return type
     * @param random         The random generator
     * @param primitiveSet   The set of terminals and non-terminals
     * @param populationSize The population size
     * @param maxDepth       Maximum tree depth
     * @param maxTries       Maximum creation attempts
     * @param returnType     The return type class
     * @return A new initializer using the full method
     */
    public static <T, R> RampedHalfAndHalf<T, R> rampedHalfAndHalf(
            RandomSource random,
            PrimitiveSet<T> primitiveSet, PopulationSize populationSize,
            MaxDepth maxDepth,
            MaxTries maxTries,
            TypeToken<R> returnType
    ) {
        return new RampedHalfAndHalf<>(
                random, primitiveSet,
                populationSize,
                maxDepth,
                maxTries,
                returnType
        );
    }
}
