package gp.impl.genetic_operator.unit;

import util.Preconditions;

public record PopulationSize(int populationSize) {
    public PopulationSize {
        // JOE: should 0 be banned also
        Preconditions.ensureTrue(
                populationSize >= 0,
                "maxDepth must be non-negative, is " + populationSize
        );
    }

    public static PopulationSize of(int populationSize) {
        return new PopulationSize(populationSize);
    }
}
