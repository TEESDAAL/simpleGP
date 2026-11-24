package gp.impl.genetic_operator;

import gp.impl.genetic_operator.crossover.Crossover;
import gp.impl.genetic_operator.crossover.ValidNodeCounter;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import gp.impl.individual.tree.Node;
import util.random.RandomSource;

public final class SingleTreeCrossover<T, Out> extends Crossover<
        T, Out,
        SingleTreeIndividual<T, Out>,
        SingleTreeIndividual<T, Out>,
        SingleTreeCrossover<T, Out>
> implements SimpleGeneticOperator<SingleTreeIndividual<T, Out>> {

    public SingleTreeCrossover(
            RandomSource random,
            int maxTries,
            int maxDepth,
            ValidNodeCounter<T> nodeCounter
    ) {
        super(maxTries, maxDepth, nodeCounter, random);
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
