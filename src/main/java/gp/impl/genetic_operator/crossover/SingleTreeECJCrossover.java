package gp.impl.genetic_operator.crossover;

import gp.impl.genetic_operator.SimpleGeneticOperator;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import gp.impl.individual.tree.Node;
import util.random.RandomSource;

public final class SingleTreeECJCrossover<T, Out> extends ECJCrossover<
        T, Out,
        SingleTreeIndividual<T, Out>,
        SingleTreeIndividual<T, Out>,
        SingleTreeECJCrossover<T, Out>
> implements SimpleGeneticOperator<SingleTreeIndividual<T, Out>> {

    /**
     * Create the object which performs SingleTree crossover.
     * @param random The source of randomness used in the crossover.
     * @param maxTries The number of times to perform crossover before giving up.
     * @param maxDepth The max depth of the resulting tree.
     * @param nodeCounter The Mechanism for finding which nodes are valid.
     * @see CommonNodeCounts for some example
     * implementations.
     */
    public SingleTreeECJCrossover(
            RandomSource random,
            int maxTries,
            int maxDepth,
            ProbabilisticValidNodeCounter<T> nodeCounter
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
