package example.function_approximation;

import com.google.common.reflect.TypeToken;
import example.function_approximation.parameters.DoubleNonTerminals;
import example.function_approximation.parameters.initial.ParameterBuilder;
import gp.core.fitness.Goal;
import gp.core.primitive_set.PrimitiveSet;
import gp.core.primitive_set.PrimitiveSetBuilder;
import gp.impl.genetic_operator.unit.MaxDepth;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import util.DataPoint;
import util.random.SourceOfRandom;

import java.util.HashSet;
import java.util.Optional;

import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.DOUBLE;

public class TestConsistency {
    final PrimitiveSet<DataPoint<Double, Double>> primitiveSet =
            PrimitiveSetBuilder.<DataPoint<Double, Double>>empty()
            .addUncachedTerminal("x", DataPoint::x, DOUBLE)
            .addUncachedTerminal("y", DataPoint::x, DOUBLE)
            .addAllNonTerminals(DoubleNonTerminals.all())
            .build();

    final TypeToken<Double> returnType = new TypeToken<>() {};

    @Test
    @DisplayName("Runs with the same seed should always produce the same result.")
    public void testConsistency() {
        var previousPopulation = Optional.empty();

        for (int i = 0; i < 10; i++) {
            System.out.println("Run "+i);
            final SourceOfRandom rand = new SourceOfRandom(42);

            final var params = ParameterBuilder.<DataPoint<Double, Double>, Double, Goal.Minimise>of()
                .initializer(new DefaultInitialiser<>(
                        rand.get(),
                        primitiveSet,
                        returnType,
                        MaxDepth.of(7)
                ))
                .breeder(new DefaultBreeder<>(rand.get(), primitiveSet, 10))
                .testEvaluator(new DefaultAssessor(rand.get(), 10))
                .trainEvaluator(new DefaultAssessor(rand.get(), 600))
                .build();

            final var currentPop = new FunctionApproximator<>(
                params.initializer(),
                params.trainEvaluator(),
                params.breeder(),
                params.testEvaluator(),
                params.scoreLogger()
            ).train(5);
            previousPopulation.ifPresent(
                    prev -> Assertions.assertEquals(
                        prev.toString(),
                        currentPop.toString()
            ));

            previousPopulation = Optional.of(currentPop);
        }
    }


    @Test
    @DisplayName("Check runs with the different seeds have "
                 + "different final populations.")
    public void testInconsistency() {
        final var previousRunFinalPopulation = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            System.out.println("Run " + i);
            final SourceOfRandom rand = new SourceOfRandom(i);
            final var params = ParameterBuilder.<DataPoint<Double, Double>, Double, Goal.Minimise>of()
                .initializer(new DefaultInitialiser<>(
                        rand.get(),
                        primitiveSet,
                        returnType,
                        MaxDepth.of(7)
                ))
                .breeder(new DefaultBreeder<>(
                        rand.get(),
                        primitiveSet,
                        10
                ))
                .testEvaluator(new DefaultAssessor(rand.get(), 10))
                .trainEvaluator(new DefaultAssessor(rand.get(), 600))
                .build();

            final var currentPop = new FunctionApproximator<>(
                params.initializer(),
                params.trainEvaluator(),
                params.breeder(),
                params.testEvaluator(),
                params.scoreLogger()
            ).train(5);
            Assertions.assertFalse(
                    previousRunFinalPopulation.contains(currentPop),
                    "Run "+i+"was already found in the population"
            );
            previousRunFinalPopulation.add(currentPop);
        }
    }
}
