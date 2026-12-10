package gp.impl.statistic;


import java.util.Collection;
import java.util.List;

/**
 * Common evaluation functions for paired values.
 */
public enum CommonEvaluationFunctions implements CollectToDouble<DoubleData> {
    /**
     * Sum absolute error.
     */
    SUM_ABSOLUTE_ERROR {
        @Override
        public double applyAsDouble(Collection<DoubleData> data) {
            return sumAbsoluteError(data);
        }
    },
    /**
     * Mean absolute error.
     */
    MEAN_ABSOLUTE_ERROR {
        @Override
        public double applyAsDouble(Collection<DoubleData> pairs) {
            return meanAbsoluteError(pairs);
        }
    },
    /**
     * Mean squared error.
     */
    MEAN_SQUARED_ERROR {
        @Override
        public double applyAsDouble(Collection<DoubleData> pairs) {
            return meanSquaredError(pairs);
        }
    },
    /**
     * Root mean squared error.
     */
    ROOT_MEAN_SQUARED_ERROR {
        @Override
        public double applyAsDouble(Collection<DoubleData> value) {
            return rootMeanSquaredError(value);
        }
    };

    /**
     * Returns the mean of the squared value of x - y.
     *
     * @param pairs The list of input points (x, y)
     * @return mean((x-y)^2)
     */
    public static double sumAbsoluteError(Collection<DoubleData> pairs) {
        double absoluteError = 0;
        for (final DoubleData pair : pairs) {
            absoluteError += pair.reduce((a, b) -> Math.abs(a - b));
        }
        return absoluteError;
    }

    /**
     * Returns the mean of the squared value of x - y.
     *
     * @param pairs The list of input points (x, y)
     * @return mean((x-y)^2)
     */
    public static double meanSquaredError(Collection<DoubleData> pairs) {
        return sumAbsoluteError(pairs) / pairs.size();
    }

    /**
     * Returns the square root of the mean squared error.
     * Useful as this error is in the same units as the input.
     *
     * @param pairs The list of input points (x, y)
     * @return sqrt(mean((x-y)^2))
     */
    public static double rootMeanSquaredError(
            Collection<DoubleData> pairs
    ) {
        return Math.sqrt(meanSquaredError(pairs));
    }

    /**
     * Returns the mean of the absolute value of x - y.
     *
     * @param pairs The list of input points (x, y)
     * @return mean(|x-y|)
     */
    public static double meanAbsoluteError(
            Collection<DoubleData> pairs
    ) {
        return sumAbsoluteError(pairs) / pairs.size();
    }

    /**
     * Returns the sum of the absolute value of x - y.
     *
     * @param pairs The list of input points (x, y)
     * @return sum(|x-y|)
     */
    public static double totalAbsoluteError(
            List<DoubleData> pairs
    ) {
        double absoluteError = 0;
        for (final DoubleData pair : pairs) {
            absoluteError += pair.reduce((a, b) -> Math.abs(a - b));
        }
        return absoluteError;
    }
}
