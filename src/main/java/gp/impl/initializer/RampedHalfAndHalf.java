package gp.impl.initializer;

import com.google.common.reflect.TypeToken;
import gp.Population;
import gp.core.initializer.IndividualInitialiser;
import gp.core.initializer.Initialiser;
import gp.core.primitive_set.PrimitiveSet;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.genetic_operator.unit.PopulationSize;
import gp.impl.individual.SingleTreeIndividual;
import util.IndividualSet;
import util.random.RandomSource;
import util.stream_util.Product;

import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;

/**
 * An initializer that creates a population of individuals using
 * the Ramped Half-and-Half method.
 * This method ranges between [2, maxDepth], and creates half of the individuals
 * using the full method and half using the grow method.
 *
 * @param <Terminal> The terminal type of the tree.
 * @param <R>        The desired return type of the tree.
 */
public class RampedHalfAndHalf<Terminal, R> implements Initialiser<
        SingleTreeIndividual<Terminal, R>
> {
    private final MaxDepth maxDepth;
    private final Function<
            MaxDepth,
            IndividualInitialiser<SingleTreeIndividual<Terminal, R>>
    > grow;

    private final Function<
            MaxDepth,
            IndividualInitialiser<SingleTreeIndividual<Terminal, R>>
    > full;

    private final PopulationSize populationSize;

    private final RandomSource random;
    private final PrimitiveSet<Terminal> primitiveSet;
    private final MaxTries maxTries;
    private final TypeToken<R> returnType;

    /**
     * Create a RampedHalfAndHalf initializer.
     *
     * @param random         The source of randomness.
     * @param primitiveSet   The set of terminals and non-terminals.
     * @param populationSize The desired population size.
     * @param maxDepth       The final maxDepth of the tree.
     * @param maxTries       the number of times to try re-creating an individual.
     * @param returnType     The desired return type of all the trees.
     */
    public RampedHalfAndHalf(
            RandomSource random, PrimitiveSet<Terminal> primitiveSet,
            PopulationSize populationSize,
            MaxDepth maxDepth,
            MaxTries maxTries,
            TypeToken<R> returnType
    ) {
        if (maxDepth.maxDepth() < 2) {
            throw new IllegalArgumentException("maxDepth must be at least 2");
        }
        this.populationSize = populationSize;
        this.maxDepth = maxDepth;
        this.full = depth -> Initialisers.full(
                random,
                primitiveSet,
                populationSize,
                maxTries,
                depth,
                returnType
        );
        this.grow = depth -> Initialisers.grow(
                random,
                primitiveSet,
                populationSize,
                maxTries,
                depth,
                returnType
        );
        this.random = random;
        this.primitiveSet = primitiveSet;
        this.maxTries = maxTries;
        this.returnType = returnType;
    }

    @Override
    public Population<SingleTreeIndividual<Terminal, R>> initialize() {
        return Product.cycle(
                IntStream.range(2, maxDepth.maxDepth() + 1)
                        .mapToObj(MaxDepth::of)
                        .toList(),
                List.of(full, grow),
                (depth, method) -> method.apply(depth).createIndividual()
        )
                .limit(populationSize.populationSize())
                .collect(Population.toPopulation());
    }

    /**
     * Attempt to enforce uniqueness of the individuals created by this initializer.
     *
     * @param numTries The number of times to try creating an individual.
     * @return A new RampedHalfAndHalf initializer that will
     * attempt to enforce uniqueness.
     */
    public RampedHalfAndHalf<Terminal, R> attemptToEnforceUniqueness(int numTries) {
        return new RampedHalfAndHalf<>(
                random, primitiveSet, populationSize, maxDepth,
                maxTries,
                returnType
        ) {
            @Override
            public Population<SingleTreeIndividual<Terminal, R>> initialize() {
                final IndividualSet<
                        SingleTreeIndividual<Terminal, R>
                > cache = IndividualSet.empty();

                return Product.cycle(
                        IntStream.range(2, maxDepth.maxDepth() + 1)
                                .mapToObj(MaxDepth::of)
                                .toList(),
                        List.of(full, grow),
                        (depth, method) -> cache.repeatUntilAbsent(
                                method.apply(depth)::createIndividual, numTries
                        )
                )
                        .limit(populationSize.populationSize())
                        .collect(Population.toPopulation());
            }
        };
    }
}
