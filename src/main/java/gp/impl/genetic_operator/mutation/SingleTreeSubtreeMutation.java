package gp.impl.genetic_operator.mutation;

import gp.core.primitive_set.PrimitiveSet;
import gp.impl.genetic_operator.SimpleGeneticOperator;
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
     * @param depthLimit   Maximum depth for generated subtrees
     * @param attemptLimit Maximum attempts to generate a valid subtree
     */
    public SingleTreeSubtreeMutation(
            RandomSource random,
            PrimitiveSet<T> primitiveSet,
            int depthLimit,
            int attemptLimit
    ) {
        super(random, primitiveSet, depthLimit, attemptLimit);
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
