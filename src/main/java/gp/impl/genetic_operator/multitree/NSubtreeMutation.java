package gp.impl.genetic_operator.multitree;

import gp.core.primitive_set.PrimitiveSet;
import gp.impl.genetic_operator.SimpleGeneticOperator;
import gp.impl.genetic_operator.UnaryGeneticOperator;
import gp.impl.genetic_operator.mutation.SingleTreeSubtreeMutation;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import gp.impl.individual.multitree.MultiTreeIndividual;
import util.Preconditions;
import util.random.RandomSource;
import util.sequence.Sequence;
import util.sequence.impls.Solo;
import util.sequence.utils.SequenceUpdater;

import java.util.function.BiFunction;

import static gp.impl.genetic_operator.multitree.MSwapNCrossover.selectIndependentIndices;

public class NSubtreeMutation<
        T, Out,
        Trees extends Sequence<SingleTreeIndividual<?, ?>>,
        I extends MultiTreeIndividual<Trees, I>
> extends UnaryGeneticOperator<
                I, Trees, Trees, I,
                NSubtreeMutation<T, Out, Trees, I>
> implements SimpleGeneticOperator<I> {
    private final RandomSource random;

    private final SingleTreeSubtreeMutation<T, Out> mutation;
    private final int nMutations;
    private final BiFunction<Trees, Lineage, I> constructor;

    public NSubtreeMutation(
            RandomSource random,
            int maxDepth,
            int maxTries,
            int nMutations,
            BiFunction<Trees, Lineage, I> constructor,
            PrimitiveSet<T> primitiveSet
    ) {
        this.random = random;
        this.nMutations = nMutations;
        this.constructor = constructor;

        this.mutation = new SingleTreeSubtreeMutation<>(
                random,
                primitiveSet,
                maxDepth,
                maxTries
        );
    }

    @Override
    protected Sequence<Trees> produceUntracked(Trees parent) {
        Preconditions.ensureTrue(
                nMutations <= parent.size(),
                "Cannot mutate more trees than exist in parent"
        );
        final int[] mutationIndices = selectIndependentIndices(
                random,
                nMutations,
                parent.size()
        );
        return performMutation(parent, mutationIndices);
    }

    private Solo<Trees> performMutation(Trees parent, int[] mutationIndices) {
        final SequenceUpdater<
                SingleTreeIndividual<?, ?>,
                Trees
        > parentTrees = SequenceUpdater.of(parent);
        for (final int i : mutationIndices) {
            final Sequence<SingleTreeIndividual<T, Out>> child = mutation.produce(
                    castIndividual(parentTrees.get())
            );
            assert child.size() == 1;
            parentTrees.to(i)
                    .orElseThrow()
                    .replace(child.getOrThrow(0));
        }
        return Solo.of(parentTrees.applyUpdates());
    }

    @SuppressWarnings("unchecked")
    private SingleTreeIndividual<T, Out> castIndividual(
            SingleTreeIndividual<?, ?> individual
    ) {
        return (SingleTreeIndividual<T, Out>) individual;
    }

    @Override
    protected Trees unwrap(I i) {
        return i.trees();
    }

    @Override
    protected I wrap(Trees trees, Lineage lineage) {
        return constructor.apply(trees, lineage);
    }
}
