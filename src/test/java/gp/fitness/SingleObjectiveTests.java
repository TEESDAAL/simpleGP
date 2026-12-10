package gp.fitness;

import gp.Population;
import gp.core.fitness.Comparison;
import gp.core.fitness.Goal;
import gp.core.fitness.SingleObjectiveFitness;
import gp.core.individual.AssessedIndividual;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.genetic_operator.unit.PopulationSize;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.initializer.Initialisers;
import gp.impl.selector.Elitism;
import org.junit.jupiter.api.Test;
import util.random.RandomSource;
import util.stream_util.StreamZipper;

import java.util.Comparator;

import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.STR;
import static gp.initializers.InitialiserTest.primitiveSet;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SingleObjectiveTests {
    final Population<SingleObjectiveFitness<Goal.Minimise>> fitnesses = Population.of(
            SingleObjectiveFitness.of(10, Goal.minimise()),
            SingleObjectiveFitness.of(2, Goal.minimise()),
            SingleObjectiveFitness.of(2.0, Goal.minimise()),
            SingleObjectiveFitness.of(4.3, Goal.minimise()),
            SingleObjectiveFitness.of(1.27, Goal.minimise()),
            SingleObjectiveFitness.of(12.20, Goal.minimise())
    );

    @Test
    public void testBehaviour() {
        assertEquals(
                Comparison.BETTER,
                fitnesses.first().compare(fitnesses.last())
        );
        assertEquals(
                Comparison.WORSE,
                SingleObjectiveFitness.of(
                        3,
                        Goal.maximise()
                ).compare(SingleObjectiveFitness.of(
                        12,
                        Goal.maximise()
                ))
        );
    }

    @Test
    public void testSorting() {
        assertEquals(
                fitnesses.stream().sorted(Comparator.comparingDouble(SingleObjectiveFitness<Goal.Minimise>::score).reversed())
                        .toList(),
                fitnesses.stream().sorted(
                        SingleObjectiveFitness.<Goal.Minimise>directComparison()
                                .fromPopulation(fitnesses)
                ).toList()
        );

        final var localSorter = SingleObjectiveFitness.<Goal.Minimise>directComparison()
                .fromPopulation(fitnesses);

        assertEquals(
                fitnesses.stream().sorted(Comparator.comparingDouble(SingleObjectiveFitness<Goal.Minimise>::score).reversed())
                        .toList(),
                fitnesses.stream()
                        .sorted(localSorter).toList()
        );
    }

    @Test
    public void elitismTest() {
        final int numElites = 3;
        final var elitism = Elitism.<
                Double, String,
                SingleTreeIndividual<Double, String>,
                SingleObjectiveFitness<Goal.Minimise>
        >of(
                numElites,
                SingleObjectiveFitness.directComparison()
        );

        final var inds = Initialisers.grow(
                RandomSource.of(12),
                primitiveSet,
                PopulationSize.of(6),
                MaxTries.of(100),
                MaxDepth.of(8),
                STR
        ).initialize();

        final Population<
                AssessedIndividual<
                        Double, String,
                        SingleTreeIndividual<Double, String>,
                        SingleObjectiveFitness<Goal.Minimise>
                >
        > evals = StreamZipper.zipOrThrow(
                inds.stream(),
                fitnesses.stream(),
                AssessedIndividual::of
        ).collect(Population.toPopulation());

        final var elites = elitism.selectorFrom(evals.individuals()).sample();
        final var best = evals.stream().sorted(Comparator.comparingDouble(i -> i.fitness().score()))
                .limit(numElites)
                .toList();
        assertEquals(numElites, elites.size());
        assertEquals(
                best,
                elites,
                "Expected!!!: " +best.stream().map(AssessedIndividual::fitness).toList()
                + "\nGot!!!: " + elites.stream().map(AssessedIndividual::fitness).toList()
        );

    }
}
