package util.random;

import java.util.Collections;
import java.util.List;

/**
 * A source of random values over bounded ranges.
 */
public interface RandomSource {

    /**
     * Creates a random source seeded with the provided value.
     *
     * @param seed the seed value
     * @return a seeded random source
     */
    static RandomSource of(final int seed) {
        return new MersenneTwisterRandomSource(seed);
    }


    /**
     * Returns an integer in the full int range.
     *
     * @return an integer sampled from the full int range
     */
    default int nextInt() {
        return nextInt(Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    /**
     * Returns an integer randomly chosen between [lowerBound, upperBound).
     *
     * @param lowerBound the lower bound inclusive
     * @param upperBound the upper bound exclusive
     * @return an integer sampled from [lowerBound, upperBound)
     */
    int nextInt(int lowerBound, int upperBound);

    /**
     * Returns a double in the full double range.
     *
     * @return a double sampled from the full double range
     */
    default double nextDouble() {
        return nextDouble(-Double.MAX_VALUE, Double.MAX_VALUE);
    }

    /**
     * Returns a double randomly chosen between [lowerBound, upperBound).
     * @implNote Floating point numbers are not uniformly distributed across the space,
     * so implementations have to careful here.
     *
     * @param lowerBound the lower bound inclusive
     * @param upperBound the upper bound exclusive
     * @return a double sampled from [lowerBound, upperBound)
     */
    double nextDouble(double lowerBound, double upperBound);

    /**
     * Returns a long in the full long range.
     *
     * @return a long sampled from the full long range
     */
    default long nextLong() {
        return nextLong(Long.MIN_VALUE, Long.MAX_VALUE);
    }

    /**
     * Returns a long randomly chosen between [lowerBound, upperBound).
     *
     * @param lowerBound the lower bound inclusive
     * @param upperBound the upper bound exclusive
     * @return a long sampled from [lowerBound, upperBound)
     */
    long nextLong(long lowerBound, long upperBound);

    /**
     * Returns a float in the full float range.
     *
     * @return a float sampled from the full float range
     */
    default float nextFloat() {
        return nextFloat(-Float.MAX_VALUE, Float.MAX_VALUE);
    }

    /**
     * Returns a float randomly chosen between [lowerBound, upperBound).
     *
     * @param lowerBound the lower bound inclusive
     * @param upperBound the upper bound exclusive
     * @return a float sampled from [lowerBound, upperBound)
     */
    float nextFloat(float lowerBound, float upperBound);

    /**
     * Shuffle elements in place, if `this.nextInt(a, b)` is uniformly distributed
     * all possible permutations are be equally likely.
     *
     * @param elements The list of elements to shuffle
     */
    default void shuffleInPlace(List<?> elements) {
        for (int i = elements.size() - 1; i >= 1; i--) {
            final int j = this.nextInt(0, i+1);
            Collections.swap(elements, i, j);
        }
    }
}
