package gp.impl.individual.multitree;

import gp.impl.genetic_operator.Lineaged;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import util.sequence.Sequence;

public interface MultiTreeIndividual<
        Trees extends Sequence<SingleTreeIndividual<?, ?>>,
        Self extends MultiTreeIndividual<Trees, Self>
> extends Lineaged {
    default int numTrees() { return trees().size(); }
    Self constructor(Trees trees, Lineage lineage);
    Lineage lineage();
    Trees trees();
}
