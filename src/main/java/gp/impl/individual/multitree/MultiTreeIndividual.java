package gp.impl.individual.multitree;

import gp.impl.genetic_operator.Lineaged;
import gp.impl.individual.lineage.Lineage;
import util.Tuple;

import java.util.function.BiFunction;

public interface MultiTreeIndividual<
        Trees extends Tuple,
        Self extends MultiTreeIndividual<Trees, Self>
> extends Lineaged {
    default int numTrees() { return trees().size(); }
    Lineage lineage();
    Trees trees();
    BiFunction<Trees, Lineage, Self> constructor();
}
