package gp.impl.individual.multitree.fixed_size;

import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.multitree.MultiTreeIndividual;
import util.Triple;

public interface ThreeTreeIndividual<
        T1, R1,
        T2, R2,
        T3, R3,
        Self extends ThreeTreeIndividual<T1, R1, T2, R2, T3, R3, Self>
> extends MultiTreeIndividual<Triple<
        SingleTreeIndividual<?, ?>,
        SingleTreeIndividual<T1, R1>,
        SingleTreeIndividual<T2, R2>,
        SingleTreeIndividual<T3, R3>
>, Self> {
    SingleTreeIndividual<T1, R1> first();
    SingleTreeIndividual<T2, R2> second();
    SingleTreeIndividual<T3, R3> third();


    @Override
    default Triple<
            SingleTreeIndividual<?, ?>,
            SingleTreeIndividual<T1, R1>,
            SingleTreeIndividual<T2, R2>,
            SingleTreeIndividual<T3, R3>
    > trees() {
        return Triple.of(this.first(), this.second(), this.third());
    }
}
