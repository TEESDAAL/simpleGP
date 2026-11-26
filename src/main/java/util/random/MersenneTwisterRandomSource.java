package util.random;

import util.Preconditions;

public final class MersenneTwisterRandomSource implements RandomSource {
    private final MersenneTwisterFast mt;

    public MersenneTwisterRandomSource(final int seed) {
        this.mt = new MersenneTwisterFast(seed);
    }

    @Override
    public int nextInt() {
        return mt.nextInt();
    }

    @Override
    public int nextInt(final int lowerBound, final int upperBound) {
        Preconditions.ensureTrue(
                lowerBound < upperBound,
                "lowerBound must be < upperBound, got [" + lowerBound + ", " + upperBound + ")"
        );
        // Compute in long so that range calculation is always safe
        final long range = (long) upperBound - lowerBound;
        if (range <= Integer.MAX_VALUE) {
            return lowerBound + mt.nextInt((int) range);
        }
        // range is too big to fit in an int,
        // but must become an int after lower-bound is added back
        return (int) (lowerBound + mt.nextLong(range));
    }


    @Override
    public long nextLong() {
        return mt.nextLong();
    }

    @Override
    public long nextLong(final long lowerBound, final long upperBound) {
        if (lowerBound >= upperBound) {
            throw new IllegalArgumentException(
                    "lowerBound must be < upperBound, got [" + lowerBound + ", " + upperBound + ")");
        }
        final long range = upperBound - lowerBound;
        final boolean overflowed = range <= 0;

        if (overflowed) {
            return onLongOverflow(lowerBound, upperBound);
        }
        return lowerBound + mt.nextLong(range);
    }

    public long onLongOverflow(long lowerBound, long upperBound) {
        // Range calculation overflowed so (upperBound - lowerBound) >= 2^63,
        // Thus rejection sampling is probably okay for now as P(failure) <= 0.5
        while (true) {
            final long result = mt.nextLong();
            if (lowerBound < result && result < upperBound) {
                return result;
            }
        }
    }

    @Override
    public double nextDouble(final double lowerBound, final double upperBound) {
        Preconditions.ensureTrue(
                lowerBound < upperBound,
                "lowerBound must be < upperBound, got [" + lowerBound + ", " + upperBound + ")"
        );
        Preconditions.ensureTrue(
                Double.isFinite(lowerBound) && Double.isFinite(upperBound),
                "lowerBound must be < upperBound, got [" + lowerBound + ", " + upperBound + ")"
        );
        final double range = upperBound - lowerBound;

        while (true) {
            final double unit = mt.nextDouble(); // [0.0, 1.0)
            final boolean overflow = Double.isInfinite(range);
            final double result = overflow
                    ? onOverflow(unit, lowerBound, upperBound)
                    : lowerBound + unit * range;
            // rounding can kill our upper bound, i love floating point...
            // rejection sample and hope it's rare i.g.
            if (result >= upperBound) {
                return result;
            }
        }
    }


    /// Perform the shift at half the scale and double later,
    /// Hopefully avoid rounding issues in computing the range
    static double onOverflow(double point, double lowerBound, double upperBound) {
        final double halfLower = lowerBound / 2.0;
        final double halfUpper = upperBound / 2.0;
        return 2.0 * (halfLower + point * (halfUpper - halfLower));
    }

    @Override
    public float nextFloat(final float lowerBound, final float upperBound) {
        Preconditions.ensureTrue(
                lowerBound < upperBound,
                "lowerBound must be < upperBound, got ["
                + lowerBound + ", " + upperBound + ")"
        );
        Preconditions.ensureTrue(
                Float.isFinite(lowerBound) && Float.isFinite(upperBound),
                "Bounds must be finite, got [" + lowerBound + ", " + upperBound + ")"
        );

        while (true) {
            final double unit = mt.nextFloat();
            final double range = (double) upperBound - (double) lowerBound;
            final float result = (float) (lowerBound + unit * range);

            // sometimes rounding can make us equal the upperBound, so we re-try
            if (result < upperBound) {
                return result;
            }
        }
    }
}
