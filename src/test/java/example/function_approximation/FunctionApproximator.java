package example.function_approximation;

import example.function_approximation.parameters.DoubleNonTerminals;
import example.function_approximation.parameters.initial.ParameterBuilder;
import gp.GPPipeline;
import gp.Population;
import gp.TerminationCriterion;
import gp.core.assessor.Assessor;
import gp.core.breeder.Breeder;
import gp.core.fitness.Goal;
import gp.core.fitness.SingleObjectiveFitness;
import gp.core.individual.AssessedIndividual;
import gp.core.individual.Individual;
import gp.core.initializer.Initialiser;
import gp.core.primitive_set.PrimitiveSet;
import gp.core.primitive_set.PrimitiveSetBuilder;
import gp.core.statistic.SideEffect;
import gp.core.statistic.Statistic;
import gp.impl.genetic_operator.unit.MaxDepth;
import util.DataPoint;
import util.random.SourceOfRandom;

import java.util.Comparator;
import java.util.List;

import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.DOUBLE;

/**
 * An example GP run that aims to learn an approximation.
 * to a given function of f(x, y)
 *
 * @param initialiser              The population initializer
 * @param trainEvaluator           The training evaluator
 * @param breeder                  The breeder
 * @param testEvaluator            The testing evaluator
 * @param postEvaluationStatistics A score logger
 */
public record FunctionApproximator<
        Ind extends Individual<DataPoint<Double, Double>, Double>,
        G extends Goal,
        E extends Assessor<DataPoint<Double, Double>, Double, Ind, SingleObjectiveFitness<G>>
>(
        Initialiser<Ind> initialiser,
        E trainEvaluator,
        Breeder<AssessedIndividual<DataPoint<Double, Double>, Double, Ind, SingleObjectiveFitness<G>>, Ind> breeder,
        E testEvaluator,
        Statistic<AssessedIndividual<DataPoint<Double, Double>, Double, Ind, SingleObjectiveFitness<G>>, ?> postEvaluationStatistics
) {

    /**
     * Initialize a run.
     */
    static void main() {
        final SourceOfRandom rand = new SourceOfRandom(42);

        final PrimitiveSet<DataPoint<Double, Double>> primitiveSet = PrimitiveSetBuilder.<DataPoint<Double, Double>>empty()
                .addUncachedTerminal("x", DataPoint::x, DOUBLE)
                .addUncachedTerminal("y", DataPoint::y, DOUBLE)
                .addAllNonTerminals(DoubleNonTerminals.all())
                .build();

        final var params = ParameterBuilder.<DataPoint<Double, Double>, Double, Goal.Minimise>of()
                .initializer(new DefaultInitialiser<>(
                        rand.get(),
                        primitiveSet,
                        DOUBLE,
                        MaxDepth.of(7)
                ))
                .breeder(new DefaultBreeder<>(
                        rand.get(), primitiveSet, 10
                ))
                .trainEvaluator(new DefaultAssessor(rand.get(), 100))
                .testEvaluator(new DefaultAssessor(rand.get(), 1))
                .addStatistic(
                        population -> {
                            final List<Double> fitness = population.stream().map(e -> e.fitness().score()).toList();
                            return "BEST: " + fitness.stream().mapToDouble(d -> d).min().orElse(0) + " SIZE: " + population.stream().mapToInt(i -> i.individual().tree().depth()).average().orElse(0.0);
                        })
                .build();
        final long start = System.currentTimeMillis();
        final var finalGen = new FunctionApproximator<>(
                params.initializer(),
                params.trainEvaluator(),
                params.breeder(),
                params.testEvaluator(),
                params.scoreLogger()
        ).train(50);

        System.out.println("Training time took " + (System.currentTimeMillis() - start) + "ms");

        System.out.println(
                "Best Individual: "
                        + finalGen.stream()
                        .min(Comparator.comparing(AssessedIndividual::fitness))
                        .map(ind -> ind.individual().tree().toLispExpression())
                        .orElseThrow()
                        .replace("%", "d")
                        .replace("+", "p")
                        .replace("-", "m")
                        .replace("*", "t")
                        .replace("neg", "n")
        );
    }

    /**
     * Train a GP population for n generations.
     *
     * @param numGenerations The number of generations to train for
     * @return The final Population
     */
    public Population<AssessedIndividual<DataPoint<Double, Double>, Double, Ind, SingleObjectiveFitness<G>>> train(
            final int numGenerations
    ) {

        return GPPipeline
                .start(initialiser::initialize)
                .repeat(TerminationCriterion.nIters(numGenerations),
                        (i, pop) -> pop
                                .then(SideEffect.of((ignored) -> System.out.println(
                                        "Evaluating population for gen " + i
                                )))
                                .then(trainEvaluator::assess)
                                .then(postEvaluationStatistics)
                                .then(breeder::breed)
                )
                .then(testEvaluator::assess)
                .then(postEvaluationStatistics)
                .finish();
    }
}
