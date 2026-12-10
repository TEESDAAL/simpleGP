package gp.impl.genetic_operator;

import gp.impl.genetic_operator.crossover.Crossover;
import gp.impl.genetic_operator.crossover.ProbabilisticValidNodeCounter;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import gp.impl.individual.tree.Node;
import util.random.RandomSource;

/**
 * A crossover implementation for {@link SingleTreeIndividual}s.
 * @param <T>
 * @param <Out>
 */
public final class SingleTreeCrossover<T, Out> extends Crossover<
        T, Out,
        SingleTreeIndividual<T, Out>,
        SingleTreeIndividual<T, Out>,
        SingleTreeCrossover<T, Out>
> implements SimpleGeneticOperator<SingleTreeIndividual<T, Out>> {

    /**
     * Create the object which performs SingleTree crossover.
     * @param random The source of randomness used in the crossover.
     * @param maxTries The number of times to perform crossover before giving up.
     * @param maxDepth The max depth of the resulting tree.
     * @param nodeCounter The Mechanism for finding which nodes are valid.
     * @see gp.impl.genetic_operator.crossover.CommonNodeCounts for some example
     * implementations.
     */
    public SingleTreeCrossover(
            RandomSource random,
            MaxTries maxTries,
            MaxDepth maxDepth,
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
