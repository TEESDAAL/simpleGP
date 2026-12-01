package gp.impl.assessor;

import gp.core.assessor.IndividualAssessor;
import gp.core.fitness.SingleObjectiveFitness;
import gp.core.individual.Individual;
import gp.impl.fitness.DefaultMultiObjectiveFitness;
import gp.impl.fitness.DefaultSingleObjectiveFitness;

import java.util.List;
import java.util.function.Function;

/**
 * An evaluator for single-objective optimization on single tree individuals.
 *
 * @param <T>       The terminal type
 * @param evaluator The function that evaluates individuals to produce fitness
 * @param <R>       The return type
 * @param <I>       The individual type
 */
public record MultiObjectiveAssessor<T, R, I extends Individual<T, R>>(
        Function<I, DefaultMultiObjectiveFitness> evaluator
) implements IndividualAssessor<T, R, I, DefaultMultiObjectiveFitness> {

    /**
     * Creates a multi-objective evaluator.
     *
     * @param evaluators the single-objective evaluators to combine
     * @param <T>        the terminal type
     * @param <R>        the return type
     * @param <I>        the individual type
     * @return a new multi-objective evaluator
     */
    public static <T, R, I extends Individual<T, R>> MultiObjectiveAssessor<
            T, R, I
            > of(
            final List<Function<I, DefaultSingleObjectiveFitness>> evaluators
    ) {
        return new MultiObjectiveAssessor<>(
                ind -> DefaultMultiObjectiveFitness.of(
                        evaluators.stream()
                                .map(ev -> (SingleObjectiveFitness) ev.apply(ind))
                                .toList()
                )
        );
    }

    /**
     * Evaluates the individual.
     *
     * @param individual the individual to evaluate
     * @return the evaluated fitness
     */
    @Override
    public DefaultMultiObjectiveFitness assessIndividual(final I individual) {
        return evaluator.apply(individual);
    }
}
