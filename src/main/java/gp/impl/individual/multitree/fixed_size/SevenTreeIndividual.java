package gp.impl.individual.multitree.fixed_size;

import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.multitree.MultiTreeIndividual;
import util.sequence.impls.Septet;

public interface SevenTreeIndividual<
        T1, R1,
        T2, R2,
        T3, R3,
        T4, R4,
        T5, R5,
        T6, R6,
        T7, R7,
        Self extends SevenTreeIndividual<T1, R1, T2, R2, T3, R3, T4, R4, T5, R5, T6, R6, T7, R7, Self>
        > extends MultiTreeIndividual<Septet<SingleTreeIndividual<?, ?>>, Self> {
    SingleTreeIndividual<T1, R1> first();
    SingleTreeIndividual<T2, R2> second();
    SingleTreeIndividual<T3, R3> third();
    SingleTreeIndividual<T4, R4> fourth();
    SingleTreeIndividual<T5, R5> fifth();
    SingleTreeIndividual<T6, R6> sixth();
    SingleTreeIndividual<T7, R7> seventh();
}
