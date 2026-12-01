package gp.impl.assessor;

import gp.core.assessor.IndividualAssessor;
import gp.core.fitness.Goal;
import gp.core.individual.Individual;
import gp.impl.fitness.DefaultSingleObjectiveFitness;
import gp.core.fitness.SingleObjectiveFitness;
import gp.impl.individual.SingleTreeIndividual;

import java.util.function.Function;

/**
 * An evaluator for single-objective optimization on single tree individuals.
 *
 * @param <T>       The terminal type
 * @param <R>       The return type
 * @param <I>       The individual type
 * @param evaluator The function that evaluates individuals to produce fitness
 */
public record SingleObjectiveAssessor<T, R, I extends Individual<T, R>>(
        Function<I, SingleObjectiveFitness> evaluator
) implements IndividualAssessor<
        T, R, I,
        SingleObjectiveFitness
> {
    /**
     * Creates a single objective evaluator from an evaluation
     * function and goal.
     *
     * @param <T>       The terminal type
     * @param evaluator The function that evaluates individuals to
     *                  produce scores
     * @param goal      The optimization goal
     * @return A new single objective evaluator
     */
    public static <T, R> SingleObjectiveAssessor<
            T, R, SingleTreeIndividual<T, R>
            > of(
            Function<SingleTreeIndividual<T, R>, Double> evaluator,
            Goal goal
    ) {
        return new SingleObjectiveAssessor<>(
                ind -> DefaultSingleObjectiveFitness.of(evaluator.apply(ind), goal)
        );
    }

    /**
     * Evaluates the individual.
     *
     * @param individual the individual to evaluate
     * @return the evaluated fitness
     */
    @Override
    public SingleObjectiveFitness assessIndividual(I individual) {
        return evaluator.apply(individual);
    }
}
