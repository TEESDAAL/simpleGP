package gp.impl.genetic_operator;

import gp.core.individual.Individual;
import gp.impl.individual.lineage.Lineage;
import util.sequence.impls.Solo;

public abstract class Identity<
        T, R,
        I extends Individual<T, R>
> extends UnaryGeneticOperator<
        T, R,
        I, I, I, I,
        Identity<T, R, I>
> {
    @Override
    protected final Solo<I> produceUntracked(I parent) {
        return Solo.of(parent);
    }

    @Override
    protected final I unwrap(I parent) {
        return parent;
    }

    protected abstract I wrap(I parent, Lineage lineage);
}
