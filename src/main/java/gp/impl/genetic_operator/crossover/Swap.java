package gp.impl.genetic_operator.crossover;

import gp.impl.genetic_operator.BinaryGeneticOperator;
import gp.impl.genetic_operator.Lineaged;
import gp.impl.individual.tree.Node;
import util.sequence.impls.Duo;

public abstract class Swap<
        T, Out,
        Parent extends Lineaged,
        Child extends Lineaged,
        Self extends Swap<T, Out, Parent, Child, Self>
> extends BinaryGeneticOperator<
        Parent,
        Node<T, Out, ?>,
        Node<T, Out, ?>,
        Child,
        Self
> {

    @Override
    protected final Duo<Node<T, Out, ?>> produceUntracked(
            Node<T, Out, ?> intermediateA,
            Node<T, Out, ?> intermediateB
    ) {
        return Duo.of(intermediateB, intermediateA);
    }
}
