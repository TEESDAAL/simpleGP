package gp.impl.genetic_operator.unit;

import util.Preconditions;

public record NumberOfMutations(int numberOfMutations) {

    public NumberOfMutations {
        Preconditions.ensureTrue(
                numberOfMutations > 0,
                "numberOfMutations must be positive, is " + numberOfMutations
        );
    }

    public static NumberOfMutations of(int numberOfMutations) {
        return new NumberOfMutations(numberOfMutations);
    }
}
