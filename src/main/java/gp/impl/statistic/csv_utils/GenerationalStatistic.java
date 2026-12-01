package gp.impl.statistic.csv_utils;

import gp.core.statistic.Statistic;

/**
 * A statistic that incorporates the generation.
 * @param <T> The Object the statistic records
 * @param <R> The intermediate type for this statistic.
 */
public interface GenerationalStatistic<T, R> {
    /**
     * Produce a statistic for this generation.
     * @implNote It is likely that this statistic knows the generation it's in by
     * capturing it. Thus, a new one should be made each generation and references
     * to the old one should be dropped.
     * @param generation The generation number
     * @return The statistic which knows which generation it's in.
     */
    Statistic<T, R> forGeneration(int generation);
}
