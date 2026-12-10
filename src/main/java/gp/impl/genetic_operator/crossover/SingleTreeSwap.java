package gp.impl.genetic_operator.crossover;

import gp.impl.genetic_operator.SimpleGeneticOperator;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import gp.impl.individual.tree.Node;

public final class SingleTreeSwap<T, Out> extends Swap<
        T, Out,
        SingleTreeIndividual<T, Out>,
        SingleTreeIndividual<T, Out>,
        SingleTreeSwap<T, Out>
> implements SimpleGeneticOperator<SingleTreeIndividual<T, Out>> {
    @Override
    protected Node<T, Out, ?> unwrap(SingleTreeIndividual<T, Out> individual) {
        return individual.tree();
    }

    @Override
    protected SingleTreeIndividual<T, Out> wrap(
            Node<T, Out, ?> tree,
            Lineage lineage
    ) {
        return SingleTreeIndividual.of(tree, lineage);
    }
}
