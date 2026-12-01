package gp.impl.statistic;

public record DoubleData(double trueValue, double predicted) {
    public static DoubleData of(double trueValue, double predicted) {
        return new DoubleData(trueValue, predicted);
    }

    public double reduce(DoubleDataReducer combiner) {
        return combiner.reduce(trueValue, predicted);
    }

    public interface DoubleDataReducer {
        double reduce(double trueValue, double predictedValue);
    }
}
