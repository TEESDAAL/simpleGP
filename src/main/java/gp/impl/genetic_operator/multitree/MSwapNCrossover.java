package gp.impl.genetic_operator.multitree;

import gp.impl.genetic_operator.BinaryGeneticOperator;
import gp.impl.genetic_operator.SimpleGeneticOperator;
import gp.impl.genetic_operator.SingleTreeCrossover;
import gp.impl.genetic_operator.crossover.CommonNodeCounts;
import gp.impl.genetic_operator.crossover.ProbabilisticValidNodeCounter;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import gp.impl.individual.multitree.MultiTreeIndividual;
import util.ArrayUtils;
import util.Preconditions;
import util.random.RandomSource;
import util.sequence.Sequence;
import util.sequence.impls.Duo;
import util.sequence.utils.SequenceUpdater;

import java.util.Arrays;
import java.util.function.BiFunction;
import java.util.stream.IntStream;

/**
 * A GP operator that crosses swaps m trees, and crosses over n.
 * Note: m+n <= {@link MultiTreeIndividual#numTrees()},
 * as the n nodes for crossover are selected to be independent of the crossover nodes
 *
 * @param <Trees> The Sequence of trees.
 * @param <I>     The type of individual to return afterward.
 */
public class MSwapNCrossover<
        Trees extends Sequence<SingleTreeIndividual<?, ?>>,
        I extends MultiTreeIndividual<Trees, I>
> extends BinaryGeneticOperator<
        I, Trees, Trees, I,
        MSwapNCrossover<Trees, I>
> implements SimpleGeneticOperator<I> {
    private final RandomSource random;

    private final SingleTreeCrossover<Object, Object> crossover;
    private final int mSwaps;
    private final int nCrossover;
    private final BiFunction<Trees, Lineage, I> constructor;

    @SuppressWarnings("unchecked")
    private <T, Out> SingleTreeCrossover<T, Out> crossover() {
        return (SingleTreeCrossover<T, Out>) crossover;
    }

    /**
     * Create a OneSwapOneCrossover operator.
     *
     * @param random The source of randomness, used to choose the indices i, j.
     */
    public MSwapNCrossover(
            RandomSource random,
            int maxDepth,
            int maxTries,
            int mSwaps,
            int nCrossover,
            ProbabilisticValidNodeCounter<?> nodeCounter,
            BiFunction<Trees, Lineage, I> constructor
    ) {
        this.random = random;
        this.mSwaps = mSwaps;
        this.nCrossover = nCrossover;
        this.constructor = constructor;

        this.crossover = new SingleTreeCrossover<>(
                random,
                maxDepth,
                maxTries,
                (ProbabilisticValidNodeCounter<Object>) nodeCounter
        );
    }

    public MSwapNCrossover(
            RandomSource random,
            int maxDepth,
            int maxTries,
            int mSwaps,
            int nCrossover,
            BiFunction<Trees, Lineage, I> constructor
    ) {
        this(
                random,
                maxDepth,
                maxTries,
                mSwaps,
                nCrossover,
                ProbabilisticValidNodeCounter.of(CommonNodeCounts.allValid()),
                constructor
        );
    }


    @Override
    protected Duo<Trees> produceUntracked(
            Trees parent1,
            Trees parent2
    ) {
        Preconditions.ensureTrue(
                parent1.size() == parent2.size(),
                "Can only cross-over parents with the same number of trees"
        );
        Preconditions.ensureTrue(
                nCrossover + mSwaps <= parent1.size(),
                "Must have at least 2 trees to perform swap crossover"
        );
        final int[] swapIndices = selectIndependentIndices(
                random,
                mSwaps,
                parent1.size()
        );
        final int[] crossoverIndices = selectIndependentIndices(
                random,
                nCrossover,
                parent1.size(),
                swapIndices
        );

        return swapAndCrossover(
                swapIndices,
                crossoverIndices,
                parent1,
                parent2
        );
    }

    private Duo<Trees> swapAndCrossover(
            int[] swapIndices,
            int[] crossoverIndices,
            Trees parent1,
            Trees parent2
    ) {
        final SequenceUpdater<
                SingleTreeIndividual<?, ?>,
                Trees
        > parent1Trees = SequenceUpdater.of(parent1);

        final SequenceUpdater<
                SingleTreeIndividual<?, ?>,
                Trees
        > parent2Trees = SequenceUpdater.of(parent2);

        swapTrees(swapIndices, parent1Trees, parent2Trees);

        crossoverTrees(crossoverIndices, parent1Trees, parent2Trees);

        return Duo.of(
                parent1Trees.applyUpdates(),
                parent2Trees.applyUpdates()
        );
    }

    private <SharedT, SharedR> void crossoverTrees(
            int[] crossoverIndices,
            SequenceUpdater<SingleTreeIndividual<?, ?>, Trees> parent1Trees,
            SequenceUpdater<SingleTreeIndividual<?, ?>, Trees> parent2Trees
    ) {
        for (final int crossoverIndex : crossoverIndices) {
            parent1Trees.to(crossoverIndex);
            parent2Trees.to(crossoverIndex);

            @SuppressWarnings("unchecked") final Sequence<
                    SingleTreeIndividual<SharedT, SharedR>
            > crossoverResults = this.<SharedT, SharedR>crossover().produce(
                    (SingleTreeIndividual<SharedT, SharedR>) parent1Trees.get(),
                    (SingleTreeIndividual<SharedT, SharedR>) parent1Trees.get()
            );
            parent1Trees.replace(crossoverResults.getOrThrow(0));
            parent2Trees.replace(crossoverResults.getOrThrow(1));
        }
    }

    private void swapTrees(
            int[] swapIndices,
            SequenceUpdater<SingleTreeIndividual<?, ?>, Trees> parent1Trees,
            SequenceUpdater<SingleTreeIndividual<?, ?>, Trees> parent2Trees
    ) {
        for (final int swapIndex : swapIndices) {
            parent1Trees.to(swapIndex);
            parent2Trees.to(swapIndex);

            final var temp = parent1Trees.get();
            parent1Trees.replace(parent2Trees.get());
            parent2Trees.replace(temp);
        }
    }

    static int[] selectIndependentIndices(
            RandomSource random,
            int numIndices,
            int listSize
    ) {
        Preconditions.ensureTrue(
                listSize >= numIndices,
                "Tried to select more indices than elements"
        );
        // very coarse measure of the ratio of indices to list size.
        if (listSize / numIndices > 2) {
            final int[] allIndices = IntStream.range(
                    0,
                    numIndices
            ).toArray();
            ArrayUtils.shuffle(allIndices, random);
            return Arrays.copyOf(allIndices, numIndices);
        }

        final int[] indices = new int[numIndices];
        for (int i = 0; i < numIndices; i++) {
            int index = random.nextInt(0, numIndices - i);
            for (int j = 0; j < i; j++) {
                // imagine we've popped out the indices
                if (index >= indices[j]) {
                    index += 1;
                }
            }
            indices[i] = index;
        }

        return indices;
    }


    private static int[] selectIndependentIndices(
            RandomSource random,
            int numIndices,
            int listSize,
            int[] excludedIndices
    ) {
        Preconditions.ensureTrue(
                listSize >= numIndices,
                "Tried to select more indices than elements"
        );
        // very coarse measure of the ratio of indices to list size.
        if (listSize / numIndices > 2) {
            final int[] allIndices = IntStream.range(0, numIndices)
                    .filter(i -> ArrayUtils.contains(
                            excludedIndices,
                            i
                    ))
                    .toArray();
            ArrayUtils.shuffle(allIndices, random);
            return Arrays.copyOf(allIndices, numIndices);
        }

        final int[] indices = new int[numIndices];
        for (int i = 0; i < numIndices; i++) {
            int index = random.nextInt(0, numIndices - i);
            for (int j = 0; j < i; j++) {
                // imagine we've popped out the indices
                if (index >= indices[j]) {
                    index += 1;
                }
            }
            indices[i] = index;
        }

        return indices;
    }

    @Override
    protected Trees unwrap(I i) {
        return i.trees();
    }

    @Override
    protected I wrap(Trees trees, Lineage lineage) {
        return constructor.apply(
                trees,
                lineage
        );
    }
}
