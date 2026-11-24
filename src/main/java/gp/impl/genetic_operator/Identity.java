package gp.impl.genetic_operator;

import gp.core.individual.Individual;
import gp.impl.individual.lineage.Lineage;
import util.sequence.impls.Solo;

import java.util.function.BiFunction;

public abstract class Identity<
        I extends Individual<?, ?>
> extends UnaryGeneticOperator<
        I, I, I, I,
        Identity<I>
> implements SimpleGeneticOperator<I> {
    public static <I extends Individual<?, ?>> Identity<I> of(
            BiFunction<I, Lineage, I> wrapper
    ) {
        return new Identity<>() {
            @Override
            protected I wrap(I parent, Lineage lineage) {
                return wrapper.apply(parent, lineage);
            }
        };
    }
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
