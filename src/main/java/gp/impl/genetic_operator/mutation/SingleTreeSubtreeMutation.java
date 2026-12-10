package gp.impl.genetic_operator.mutation;

import com.google.common.reflect.TypeToken;
import gp.core.primitive_set.PrimitiveSet;
import gp.impl.genetic_operator.SimpleGeneticOperator;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import gp.impl.individual.tree.Node;
import util.random.RandomSource;

public class SingleTreeSubtreeMutation<T, Out> extends SubtreeMutation<
        T, Out,
        SingleTreeIndividual<T, Out>,
        SingleTreeIndividual<T, Out>,
        SingleTreeSubtreeMutation<T, Out>
> implements SimpleGeneticOperator<SingleTreeIndividual<T, Out>> {

    /**
     * @param random       The random number generator
     * @param primitiveSet The set of terminals and non-terminals.
     * @param maxDepth     Maximum depth for generated subtrees
     * @param maxTries     Maximum attempts to generate a valid subtree
     */
    public SingleTreeSubtreeMutation(
            RandomSource random,
            PrimitiveSet<T> primitiveSet,
            MaxDepth maxDepth,
            MaxTries maxTries,
            TypeToken<Out> rootReturnType
    ) {
        super(random, primitiveSet, maxDepth, maxTries, rootReturnType);
    }

    @Override
    protected Node<T, Out, ?> unwrap(SingleTreeIndividual<T, Out> parent) {
        return parent.tree();
    }

    @Override
    protected SingleTreeIndividual<T, Out> wrap(
            Node<T, Out, ?> intermediateForm,
            Lineage lineage
    ) {
        return SingleTreeIndividual.of(intermediateForm, lineage);
    }
}
