package gp.core.statistic;

import gp.Population;
import gp.core.fitness.Fitness;
import gp.core.individual.AssessedIndividual;
import gp.core.individual.Individual;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class StatisticBuilder<
        T, R,
        I extends Individual<T, R>,
        F extends Fitness<F>
> {
    final String nameValueSeparator;
    final String statisticSeparator;

    final Map<
            String,
            Function<Stream<AssessedIndividual<T, R, I, F>>, Object>
    > statistics = new LinkedHashMap<>();

    Consumer<String> log = System.out::println;

    private StatisticBuilder(
            String nameValueSeparator,
            String statisticSeparator
    ) {
        this.nameValueSeparator = nameValueSeparator;
        this.statisticSeparator = statisticSeparator;
    }


    public static <
            T, R,
            I extends Individual<T, R>,
            F extends Fitness<F>
    > StatisticBuilder<T, R, I, F> separator(
            String nameValueSeparator,
            String statisticSeparator
    ) {
        return new StatisticBuilder<>(
                nameValueSeparator,
                statisticSeparator
        );
    }

    public StatisticBuilder<T, R, I, F> ofIndividuals(
            String name,
            Function<Stream<I>, Object> toString
    ) {
        if (statistics.containsKey(name)) {
            throw new IllegalArgumentException(
                    "The name "
                    + name
                    + " is already used in this statistic"
            );
        }

        statistics.put(
                name,
                is -> toString.apply(is.map(AssessedIndividual::individual))
        );

        return this;
    }

    public StatisticBuilder<T, R, I, F> ofFitnesses(
            String name,
            Function<Stream<F>, Object> toString
    ) {
        if (statistics.containsKey(name)) {
            throw new IllegalArgumentException(
                    "The name "
                    + name
                    + " is already used in this statistic"
            );
        }
        statistics.put(
                name,
                is -> toString.apply(is.map(AssessedIndividual::fitness))
        );
        return this;
    }

    public StatisticBuilder<T, R, I, F> logTo(Consumer<String> log) {
        this.log = log;
        return this;
    }

    public Statistic<AssessedIndividual<T, R, I, F>, String> build() {
        return new Statistic<>() {
            @Override
            public String statistic(
                    Population<AssessedIndividual<T, R, I, F>> population
            ) {
                return statistics.entrySet().stream().map(
                        e -> e.getKey()
                             + nameValueSeparator
                             + e.getValue().apply(population.stream())
                                     .toString()
                ).collect(Collectors.joining(statisticSeparator));
            }

            @Override
            public Consumer<String> log() {
                return log;
            }
        };
    }

}
