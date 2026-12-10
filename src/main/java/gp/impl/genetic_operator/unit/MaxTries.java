package gp.impl.genetic_operator.unit;

import util.Preconditions;

public record MaxTries(int maxTries) {
    public MaxTries {
        Preconditions.ensureTrue(
                maxTries > 0,
                "maxTries must be positive, is " + maxTries
        );
    }

    public static MaxTries of(int maxTries) {
        return new MaxTries(maxTries);
    }
}
