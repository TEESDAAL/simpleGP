package gp.impl.genetic_operator;

import util.sequence.Sequence;

import java.util.List;

public abstract class BinaryGeneticOperator<
        P extends Lineaged,
        PIntermediate,
        Intermediate,
        I extends Lineaged,
        Self extends BinaryGeneticOperator<P, PIntermediate, Intermediate, I, Self>
> extends GeneticOperator<
        P,
        PIntermediate,
        Intermediate, I,
        Self
> {
    public final Sequence<I> produce(P parentA, P parentB) {
        return produce(List.of(parentA, parentB));
    }

    /**
     * The production method the implementor will call.
     * The future implementations of this method do not have to handle tracking lineage.
     * @param parents The parents that produced the given individual.
     * @return The sequence of produced individuals.
     */
    protected final Sequence<Intermediate> produceUntracked(List<PIntermediate> parents) {
        assert parents.size() == 2;
        return produceUntracked(
                parents.getFirst(),
                parents.get(1)
        );
    }

    protected abstract Sequence<Intermediate> produceUntracked(
            PIntermediate intermediateA,
            PIntermediate intermediateB
    );

    @Override
    public final int arity() {
        return 2;
    }
}
