package gp.impl.individual.multitree.fixed_size;

import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.multitree.MultiTreeIndividual;
import util.Quadruple;

public interface FourTreeIndividual<
        T1, R1,
        T2, R2,
        T3, R3,
        T4, R4,
        Self extends FourTreeIndividual<T1, R1, T2, R2, T3, R3, T4, R4, Self>
> extends MultiTreeIndividual<Quadruple<
        SingleTreeIndividual<?, ?>,
        SingleTreeIndividual<T1, R1>,
        SingleTreeIndividual<T2, R2>,
        SingleTreeIndividual<T3, R3>,
        SingleTreeIndividual<T4, R4>
>, Self> {
    SingleTreeIndividual<T1, R1> first();
    SingleTreeIndividual<T2, R2> second();
    SingleTreeIndividual<T3, R3> third();
}
