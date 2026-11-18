package gp.impl.individual.multitree.fixed_size;

import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.multitree.MultiTreeIndividual;
import util.sequence.impls.Duo;


public interface TwoTreeIndividual<
        T1, R1,
        T2, R2,
        Self extends TwoTreeIndividual<T1, R1, T2, R2, Self>
> extends MultiTreeIndividual<Duo<SingleTreeIndividual<?, ?>>, Self> {
    SingleTreeIndividual<T1, R1> first();
    SingleTreeIndividual<T2, R2> second();
}

