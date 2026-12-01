package gp.impl.genetic_operator.crossover;

import gp.impl.selector.random.DistributionBuilder;
import gp.impl.selector.random.WeightedRandomSampler;
import util.random.RandomSource;

public interface ProbabilisticValidNodeCounter<T> {
    ValidNodeCounter<T> chooseSampler();
    static <T> ProbabilisticValidNodeCounter<T> of(ValidNodeCounter<T> counter) {
        return () -> counter;
    }

    static <T> ProbabilisticValidNodeCounter<T> of(
            RandomSource random,
            ValidNodeCounter<T> defaultCounter,
            double firstProbability, ValidNodeCounter<T> firstCounter
    ) {
        final WeightedRandomSampler<ValidNodeCounter<T>> sampler = DistributionBuilder
                .withDefault(defaultCounter)
                .addElement(firstProbability, firstCounter)
                .toSampler(random);
        return sampler::sample;
    }
    static <T> ProbabilisticValidNodeCounter<T> of(
            RandomSource random,
            ValidNodeCounter<T> defaultCounter,
            double firstProbability, ValidNodeCounter<T> firstCounter,
            double secondProbability, ValidNodeCounter<T> secondCounter
    ) {
        final WeightedRandomSampler<ValidNodeCounter<T>> sampler = DistributionBuilder
                .withDefault(defaultCounter)
                .addElement(firstProbability, firstCounter)
                .addElement(secondProbability, secondCounter)
                .toSampler(random);
        return sampler::sample;
    }
    static <T> ProbabilisticValidNodeCounter<T> of(
            RandomSource random,
            ValidNodeCounter<T> defaultCounter,
            double firstProbability, ValidNodeCounter<T> firstCounter,
            double secondProbability, ValidNodeCounter<T> secondCounter,
            double thirdProbability, ValidNodeCounter<T> thirdCounter
    ) {
        final WeightedRandomSampler<ValidNodeCounter<T>> sampler = DistributionBuilder
                .withDefault(defaultCounter)
                .addElement(firstProbability, firstCounter)
                .addElement(secondProbability, secondCounter)
                .addElement(thirdProbability, thirdCounter)
                .toSampler(random);
        return sampler::sample;
    }
}
