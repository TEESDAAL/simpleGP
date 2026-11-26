package gp.impl.statistic.csv_utils;

import gp.core.statistic.Statistic;

public interface GenerationalStatistic<T> {
    Statistic<T, String> atGeneration(int generation);
}
