package gp.impl.individual.multitree.fixed_size;

import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.multitree.MultiTreeIndividual;
import util.Pair;


public interface TwoTreeIndividual<
        T1, R1,
        T2, R2,
        Self extends TwoTreeIndividual<T1, R1, T2, R2, Self>
> extends MultiTreeIndividual<Pair<
        SingleTreeIndividual<?, ?>,
        SingleTreeIndividual<T1, R2>,
        SingleTreeIndividual<T2, R2>
>, Self> {
    SingleTreeIndividual<T1, R1> first();
    SingleTreeIndividual<T2, R2> second();
}
