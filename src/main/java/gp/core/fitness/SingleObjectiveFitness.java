package gp.core.fitness;

import gp.impl.fitness.SingleObjectiveFitnessImpl;

/**
 * Interface representing single-objective fitness,
 * which includes a score and an optimization goal.
 */
public interface SingleObjectiveFitness<G extends Goal> extends DirectlyComparableFitness<
        SingleObjectiveFitness<G>
> {

    static <G extends Goal> SingleObjectiveFitness<G> of(double score, G goal) {
        return SingleObjectiveFitnessImpl.of(score, goal);
    }

    /**
     * Gets the fitness score.
     * @return The fitness score
     */
    double score();

    /**
     * Gets the optimization goal.
     * @return The optimization goal
     */
    G goal();

    @Override
    default Comparison compare(
            SingleObjectiveFitness<G> other
    ) {
        return switch (this.goal()) {
            case Goal.Maximise _ -> Comparison.compareMax(this.score(), other.score());
            case Goal.Minimise _ -> Comparison.compareMin(this.score(), other.score());
        };
    }

    static <G extends Goal> Fitness<SingleObjectiveFitness<G>> directComparison() {
        return _ -> SingleObjectiveFitness::compare;
    }
}
