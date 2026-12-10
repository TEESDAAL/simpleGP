package gp.impl.fitness;

import gp.core.fitness.Goal;
import gp.core.fitness.SingleObjectiveFitness;

import java.util.function.Function;

/**
 * Record representing single-objective fitness with a score and optimization goal.
 *
 * @param score The fitness score
 * @param goal  The optimization goal
 */
public record SingleObjectiveFitnessImpl<G extends Goal>(
        double score, G goal
) implements SingleObjectiveFitness<G> {
    /**
     * Factory method to create a SingleObjectiveFitness instance.
     *
     * @param score The fitness score
     * @param goal  The optimization goal
     * @return A new SingleObjectiveFitness instance
     */
    public static <G extends Goal> SingleObjectiveFitnessImpl<G> of(
            double score,
            G goal
    ) {
        return new SingleObjectiveFitnessImpl<>(score, goal);
    }

    /**
     * Maps the score using the provided mapper function,
     * returning a new SingleObjectiveFitness.
     *
     * @param mapper The function to map the score
     * @return A new SingleObjectiveFitness with the mapped score and same goal
     */
    public SingleObjectiveFitnessImpl<G> map(final Function<Double, Double> mapper) {
        return SingleObjectiveFitnessImpl.of(
                mapper.apply(this.score()),
                this.goal()
        );
    }
}
