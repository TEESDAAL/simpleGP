package example.function_approximation;

import gp.Population;
import gp.core.breeder.Breeder;
import gp.core.fitness.SingleObjectiveFitness;
import gp.core.individual.AssessedIndividual;
import gp.core.primitive_set.PrimitiveSet;
import gp.impl.breeder.NaiveBreeder;
import gp.impl.genetic_operator.Identity;
import gp.impl.genetic_operator.SingleTreeCrossover;
import gp.impl.genetic_operator.crossover.CommonNodeCounts;
import gp.impl.genetic_operator.crossover.ProbabilisticValidNodeCounter;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import gp.impl.selector.Elitism;
import gp.impl.selector.TournamentSelection;
import gp.impl.selector.random.DistributionBuilder;
import util.operator.Operator;
import util.random.RandomSource;
import util.sequence.Sequence;

public class DefaultBreeder<T, R> implements Breeder<AssessedIndividual<T, R, SingleTreeIndividual<T, R>, SingleObjectiveFitness>, SingleTreeIndividual<T, R>> {
    protected final RandomSource random;
    protected final int populationSize = 1000;
    protected final int tournamentSize = 7;
    protected final int elitismCount = 0;
    protected final PrimitiveSet<T> primitiveSet;

    protected final Breeder<AssessedIndividual<
            T, R,
            SingleTreeIndividual<T, R>,
            SingleObjectiveFitness
            >, SingleTreeIndividual<T, R>> breeder;


    public DefaultBreeder(
            RandomSource random,
            PrimitiveSet<T> primitiveSet,
            int maxDepth
    ) {
        this.random = random;
        this.primitiveSet = primitiveSet;
        final var sampler = DistributionBuilder.<Operator<SingleTreeIndividual<T, R>, Sequence<SingleTreeIndividual<T, R>>>>empty()
                .addElement(
                        0.65,
                        new SingleTreeCrossover<>(
                                random, 10, maxDepth,
                                ProbabilisticValidNodeCounter.of(CommonNodeCounts.allValid())
                        )
                )
                .addDefault(new Identity<>() {
                    @Override
                    protected SingleTreeIndividual<T, R> wrap(
                            SingleTreeIndividual<T, R> parent,
                            Lineage lineage
                    ) {
                        return SingleTreeIndividual.of(
                                parent.tree(),
                                lineage
                        );
                    }
                })
                .toSampler(random);

        this.breeder = new NaiveBreeder<>(
                sampler,
                populationSize,
                new TournamentSelection<>(
                        random,
                        this.tournamentSize,
                        SingleObjectiveFitness.directComparison()
                ),
                new Elitism<>(
                        elitismCount,
                        SingleObjectiveFitness.directComparison()
                )
        );
    }

    @Override
    public Population<SingleTreeIndividual<T, R>> breed(
            Population<AssessedIndividual<T, R, SingleTreeIndividual<T, R>, SingleObjectiveFitness>> population
    ) {
        return this.breeder.breed(population);
    }
}
