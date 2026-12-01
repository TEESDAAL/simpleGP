package gp.impl.individual.multitree.fixed_size;

import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.multitree.MultiTreeIndividual;
import util.sequence.impls.Trio;

public interface ThreeTreeIndividual<
        T1, R1,
        T2, R2,
        T3, R3,
        Self extends ThreeTreeIndividual<T1, R1, T2, R2, T3, R3, Self>
> extends MultiTreeIndividual<Trio<SingleTreeIndividual<?, ?>>, Self> {
    SingleTreeIndividual<T1, R1> first();
    SingleTreeIndividual<T2, R2> second();
    SingleTreeIndividual<T3, R3> third();


    @Override
    default Trio<SingleTreeIndividual<?, ?>> trees() {
        return Trio.of(first(), second(), third());
    }
}
