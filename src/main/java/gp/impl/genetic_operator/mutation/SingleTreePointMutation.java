package gp.impl.genetic_operator.mutation;

import com.google.common.reflect.TypeToken;
import gp.core.primitive_set.PrimitiveSet;
import gp.impl.genetic_operator.SimpleGeneticOperator;
import gp.impl.genetic_operator.crossover.ProbabilisticValidNodeCounter;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import gp.impl.individual.tree.Node;
import util.random.RandomSource;

public class SingleTreePointMutation<T, Out> extends PointMutation<
        T, Out,
        SingleTreeIndividual<T, Out>,
        SingleTreeIndividual<T, Out>,
        SingleTreePointMutation<T, Out>
> implements SimpleGeneticOperator<SingleTreeIndividual<T, Out>> {
    SingleTreePointMutation(
            RandomSource random,
            PrimitiveSet<T> primitiveSet,
            TypeToken<Out> rootReturnType,
            MaxTries maxTries,
            ProbabilisticValidNodeCounter<T> nodeCounter
    ) {
        super(
                random,
                primitiveSet,
                rootReturnType,
                maxTries,
                nodeCounter
        );
    }

    @Override
    protected Node<T, Out, ?> unwrap(
            SingleTreeIndividual<T, Out> individual
    ) {
        return individual.tree();
    }

    @Override
    protected SingleTreeIndividual<T, Out> wrap(
            Node<T, Out, ?> intermediateForm,
            Lineage lineage
    ) {
        return SingleTreeIndividual.of(intermediateForm, lineage);
    }
}
