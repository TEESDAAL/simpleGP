package gp.impl.genetic_operator;

import gp.impl.individual.lineage.Lineage;
import util.operator.Operator;
import util.sequence.Sequence;

import java.util.ArrayList;
import java.util.List;

public abstract class GeneticOperator<
        Parent extends Lineaged,
        ParentIntermediate,
        ChildIntermediate,
        Child extends Lineaged,
        Self extends GeneticOperator<
                Parent,
                ParentIntermediate,
                ChildIntermediate,
                Child,
                Self
        >
> implements Operator<Parent, Sequence<Child>> {
    /**
     * Produces output from a list of parents.
     *
     * @param parents The list of parents to operate on
     * @return The produced output
     */
    public final Sequence<Child> produce(List<Parent> parents) {
        final List<ParentIntermediate> intermediateParents = new ArrayList<>(
                parents.size()
        );
        final boolean shouldTrack = shouldTrackAndPopulateParents(
                parents,
                intermediateParents
        );

        if (shouldTrack) {
            return produceUntracked(intermediateParents).map(
                    i -> wrap(i, Lineage.UNTRACKED)
            );
        }

        return produceUntracked(intermediateParents).map(
                i -> this.wrap(
                        i, Lineage.descendant(
                                self(),
                                parents
                        )
                )
        );
    }

    private boolean shouldTrackAndPopulateParents(
            List<Parent> parents,
            List<ParentIntermediate> intermediateParents
    ) {
        boolean shouldTrack = false;
        for (final Parent parent : parents) {
            shouldTrack |= parent.lineage().isTracked();
            intermediateParents.add(unwrap(parent));
        }
        return shouldTrack;
    }

    /**
     * The abstract method that converts the parent type into
     * whatever intermediate type.
     *
     * @param parent The parent individual
     * @return The returned individual
     */
    protected abstract ParentIntermediate unwrap(Parent parent);

    /**
     * The abstract method that converts the base output into the desired type.
     * Also allows wrapping up the linage.
     *
     * @param intermediateForm The intermediate form of the
     *                         operation, usually this will end up
     *                         looking like being the underlying tree.
     * @param lineage          The Linage of this produced individual.
     *                         Will be {@link Lineage#UNTRACKED} if
     *                         <i>all</i> the parents are untracked.
     * @return The desired final individual.
     */
    protected abstract Child wrap(
            ChildIntermediate intermediateForm,
            Lineage lineage
    );

    /**
     * The production method the implementor will call.
     * The future implementations of this method do not have to
     * handle tracking lineage.
     *
     * @param parents The parents that produced the given individual.
     * @return The sequence of produced individuals.
     */
    protected abstract Sequence<ChildIntermediate> produceUntracked(
            List<ParentIntermediate> parents
    );

    /**
     * @return this, allows for the recovery of the original type/generic.
     */
    @SuppressWarnings("unchecked")
    protected final Self self() {
        return (Self) this;
    }
}
