package util.random;


import java.util.function.Supplier;

/**
 * Supplies mutable random sources from a shared seed.
 */
public class SourceOfRandom implements Supplier<RandomSource> {
    private final RandomSource randomSource;

    /**
     * Creates a new seeded random source supplier.
     *
     * @param seed the initial seed value
     */
    public SourceOfRandom(int seed) {
        this.randomSource = RandomSource.of(seed);
    }

    /**
     * Returns a new random source derived from the current state.
     * This new random should be be independent of the last one.
     *
     * @return a fresh random source
     */
    @Override
    public RandomSource get() {
        return RandomSource.of(randomSource.nextInt());
    }
}
