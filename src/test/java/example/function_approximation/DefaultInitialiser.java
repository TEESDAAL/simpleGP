package example.function_approximation;

import com.google.common.reflect.TypeToken;
import gp.Population;
import gp.core.initializer.Initialiser;
import gp.core.primitive_set.PrimitiveSet;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.genetic_operator.unit.PopulationSize;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.initializer.Initialisers;
import util.random.RandomSource;

public class DefaultInitialiser<T, R> implements Initialiser<SingleTreeIndividual<T, R>> {
    final Initialiser<SingleTreeIndividual<T, R>> initialiser;
    public final MaxDepth maxDepth;
    final PopulationSize startingPopulationSize = PopulationSize.of(1000);
    protected final PrimitiveSet<T> primitiveSet;

    public DefaultInitialiser(
            RandomSource random,
            PrimitiveSet<T> primitiveSet,
            TypeToken<R> returnType,
            MaxDepth maxDepth
    ) {
        this.initialiser = Initialisers.rampedHalfAndHalf(
                random,
                primitiveSet, startingPopulationSize,
                maxDepth,
                MaxTries.of(100),
                returnType
        ).attemptToEnforceUniqueness(100);

        this.primitiveSet = primitiveSet;
        this.maxDepth = maxDepth;
    }

    @Override
    public Population<SingleTreeIndividual<T, R>> initialize() {
        return this.initialiser.initialize();
    }
}
