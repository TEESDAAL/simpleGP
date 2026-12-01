package gp.core.assessor;

import gp.Population;
import util.Parallelizeable;
import gp.core.fitness.Fitness;
import gp.core.individual.AssessedIndividual;
import gp.core.individual.Individual;

/**
 * An evaluator interface, which evaluates individuals one at a time.
 *
 * @param <R> The return type
 * @param <T> The terminal type
 * @param <I> The individual type
 * @param <F> The fitness type
 */
@FunctionalInterface
public interface IndividualAssessor<
        T, R,
        I extends Individual<T, R>,
        F extends Fitness<F>
> extends Assessor<T, R, I, F>, Parallelizeable {
    /**
     * Assess a single individual.
     *
     * @param individual The individual to evaluate
     * @return The evaluated individual with fitness
     */
    F assessIndividual(I individual);

    @Override
    default Population<AssessedIndividual<T, R, I, F>> assess(
            Population<I> population
    ) {
        return Population.of(
                this.parallelize(
                        population.individuals().stream(),
                        i -> AssessedIndividual.of(i, assessIndividual(i))
                ).toList()
        );
    }

    @Override
    default boolean shouldParallelize() {
        return true;
    }
}
