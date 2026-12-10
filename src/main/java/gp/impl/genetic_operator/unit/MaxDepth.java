package gp.impl.genetic_operator.unit;

import util.Preconditions;

public record MaxDepth(int maxDepth) {
    public MaxDepth {
        Preconditions.ensureTrue(
                maxDepth > 0,
                "maxDepth must be positive, is " + maxDepth
        );
    }

    public static MaxDepth of(int maxDepth) {
        return new MaxDepth(maxDepth);
    }
}
