package performance;

import example.function_approximation.DefaultInitialiser;
import gp.core.primitive_set.PrimitiveSet;
import gp.core.primitive_set.PrimitiveSetBuilder;
import gp.impl.genetic_operator.unit.MaxDepth;
import org.junit.jupiter.api.Test;
import util.DataPoint;
import util.Repeat;
import util.random.RandomSource;

import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.ANY;
import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.DOUBLE;
import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.STR;

public class TestNodeEvaluationPerformance {
    final PrimitiveSet<DataPoint<Double, Double>> primitiveSet =
            PrimitiveSetBuilder.<DataPoint<Double, Double>>empty()
            .addUncachedTerminal("x", DataPoint::x, DOUBLE)
            .addUncachedTerminal("y", DataPoint::y, DOUBLE)
            .addNonTerminal("max", Math::max, DOUBLE, DOUBLE, DOUBLE)
            .addNonTerminal("min", Math::min, DOUBLE, DOUBLE, DOUBLE)
            .addNonTerminal("neg", x -> -x, DOUBLE, DOUBLE)
            .addNonTerminal("toStr", Object::toString, ANY, STR)
            .build();
    @Test
    public void checkNodeEvaluationTimes() {
        final RandomSource rand = RandomSource.of(12);
        final var pop =
                new DefaultInitialiser<>(
                        rand,
                        primitiveSet,
                        STR,
                        MaxDepth.of(7)
                ).initialize();
        System.out.println("WARMUP");
        Repeat.of(
            100,
            () -> pop.individuals().forEach(p -> p.evaluate(DataPoint.of(
                rand.nextDouble(-10, 10),
                rand.nextDouble(-10, 10)
            )))
        );

        final long start = System.currentTimeMillis();
        final int testEvaluations = 1000;
        Repeat.of(
            1000,
            () -> pop.individuals().forEach(p -> p.evaluate(DataPoint.of(
                rand.nextDouble(-10, 10),
                rand.nextDouble(-10, 10))
            ))
        );

        System.out.println(pop.size()*testEvaluations + " evals in" + (System.currentTimeMillis() - start) + "ms");
        System.out.println("Average individual size: "+ pop.individuals().stream().mapToInt(p -> p.tree().depth()).average().orElse(0.0));
    }
}
