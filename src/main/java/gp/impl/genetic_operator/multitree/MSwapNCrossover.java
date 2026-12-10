package gp.impl.genetic_operator.multitree;

import gp.impl.genetic_operator.BinaryGeneticOperator;
import gp.impl.genetic_operator.Lineaged;
import gp.impl.genetic_operator.SimpleGeneticOperator;
import gp.impl.genetic_operator.SingleTreeCrossover;
import gp.impl.genetic_operator.crossover.CommonNodeCounts;
import gp.impl.genetic_operator.crossover.ProbabilisticValidNodeCounter;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import gp.impl.individual.multitree.MultiTreeIndividual;
import util.ArrayUtils;
import util.EvilFunction;
import util.Preconditions;
import util.Tuple;
import util.random.RandomSource;
import util.sequence.Sequence;
import util.sequence.impls.Duo;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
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
        Ind extends SingleTreeIndividual<?, ?>,
        Trees extends Tuple<Ind, Trees>,
        I extends MultiTreeIndividual<Trees, I>
> extends BinaryGeneticOperator<
        I, Trees, Trees, I,
        MSwapNCrossover<Ind, Trees, I>
> implements SimpleGeneticOperator<I> {
    private final RandomSource random;

    // please don't break my types...
    private final SingleTreeCrossover crossover;
    private final int mSwaps;
    private final int nCrossover;
    private final BiFunction<Trees, Lineage, I> constructor;


    /**
     * Create a OneSwapOneCrossover operator.
     *
     * @param random The source of randomness, used to choose the indices i, j.
     */
    public MSwapNCrossover(
            RandomSource random,
            MaxDepth maxDepth,
            MaxTries maxTries,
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
                maxTries,
                maxDepth,
                nodeCounter
        );
    }

    public MSwapNCrossover(
            RandomSource random,
            MaxDepth maxDepth,
            MaxTries maxTries,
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
            Trees parentA,
            Trees parentB
    ) {
        Preconditions.ensureTrue(
                parentA.size() == parentB.size(),
                "Can only cross-over parents with the same number of trees"
        );
        Preconditions.ensureTrue(
                nCrossover + mSwaps <= parentA.size(),
                "Must have at least 2 trees to perform swap crossover"
        );
        final int[] independentIndices = selectIndependentIndices(
                random,
                mSwaps + nCrossover,
                parentA.size()
        );

        return swapAndCrossover(
                Arrays.copyOfRange(independentIndices, 0, mSwaps),
                Arrays.copyOfRange(
                        independentIndices,
                        mSwaps,
                        independentIndices.length
                ),
                parentA,
                parentB
        );
    }

    private Duo<Trees> swapAndCrossover(
            int[] swapIndices,
            int[] crossoverIndices,
            Trees parentA,
            Trees parentB
    ) {
        @SuppressWarnings("unchecked")
        final List<Duo<Ind>> crossoverResults = Arrays.stream(crossoverIndices)
                .mapToObj(i -> (Duo<Ind>) crossover.produce(
                        parentA.getOrThrow(i),
                        parentB.getOrThrow(i)
                )).toList();

        final Trees childA = parentA.map(new ApplySwapAndCrossover<>(
                parentB,
                crossoverIndices,
                swapIndices,
                crossoverResults.iterator(),
                Duo::first
        ));

        final Trees childB = parentA.map(new ApplySwapAndCrossover<>(
                parentB,
                crossoverIndices,
                swapIndices,
                crossoverResults.iterator(),
                Duo::second
        ));

        return Duo.of(childA, childB);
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



/*
MultiTreeOperatorBuilder.startFrom(random, MyIndividual::trees, MyIndividual::constructor)
    .addExclus
    .addSharedOperator(3, SubtreeMutation) //
 */

/*
MultiTreeOperatorBuilder.startFrom(random, MyIndividual::trees, MyIndividual::constructor)
    .addOperator(3, SubtreeMutation...)
    .addOperator(3, Crossover ...)
    .addOpera
 */
interface MultiTreeOperatorBuilder<
        I extends Lineaged,
        IntermediateForm
> {
    static <
            I extends Lineaged,
            IntermediateForm
    > MultiTreeOperatorBuilder<I, IntermediateForm> startFrom(
            RandomSource random,
            Function<I, IntermediateForm> wrapper,
            BiFunction<Lineage, IntermediateForm, I> unwrapper
    ) {
        throw new UnsupportedOperationException("TODO");
    }
    MultiTreeOperatorBuilder<I, IntermediateForm> addExclusiveOperator(
            int treesToEffect,
            SimpleGeneticOperator<IntermediateForm> operator
    );


    SimpleGeneticOperator<I> build();
}

final class MultiTreeOperatorBuilderImpl<
        I extends MultiTreeIndividual<Trees, I>,
        Trees extends Tuple<SingleTreeIndividual<?, ?>, Trees>
> implements MultiTreeOperatorBuilder<I, Trees> {
    private final RandomSource random;
    private final Function<I, Trees> unwrapper;
    private final BiFunction<Trees, Lineage, I> wrapper;
    private final Map<SimpleGeneticOperator<Trees>, Integer> operators = new HashMap<>();
    int totalTreesOperatedOn = 0;
    MultiTreeOperatorBuilderImpl(
            RandomSource random,
            Function<I, Trees> unwrapper,
            BiFunction<Trees, Lineage, I> wrapper
    ) {
        this.random = random;
        this.unwrapper = unwrapper;
        this.wrapper = wrapper;
    }


    @Override
    public MultiTreeOperatorBuilder<I, Trees> addExclusiveOperator(
            int treesToEffect,
            SimpleGeneticOperator<Trees> operator
    ) {
        Preconditions.ensureFalse(
                operators.containsKey(operator),
                "Operator "+operator+" is already in builder"
        );
        totalTreesOperatedOn += treesToEffect;
        operators.put(operator, treesToEffect);
        return this;
    }

    @Override
    public BuiltOperator<I, Trees> build() {
        return new BuiltOperator<>() {
            @Override
            protected Trees unwrap(I i) {
                return unwrapper.apply(i);
            }

            @Override
            protected I wrap(
                    Trees trees,
                    Lineage lineage
            ) {
                return wrapper.apply(trees, lineage);
            }

            @Override
            protected Sequence<Trees> produceUntracked(
                    Trees intermediateA,
                    Trees intermediateB
            ) {
                throw new UnsupportedOperationException("TODO");
            }
        };
    }
}



abstract class BuiltOperator<
        I extends Lineaged,
        Intermediate
> extends BinaryGeneticOperator<
        I,
        Intermediate,
        Intermediate,
        I,
        BuiltOperator<I, Intermediate>
> implements SimpleGeneticOperator<I> {}

class ApplySwapAndCrossover<
        Ind,
        Trees extends Tuple<Ind, Trees>
> implements EvilFunction<Ind> {
    final Trees otherParent;
    final int[] crossoverIndices;
    final int[] swapIndices;

    final Iterator<Duo<Ind>> crossoverResults;
    final Function<Duo<Ind>, Ind> childSelector;

    ApplySwapAndCrossover(
            Trees otherParent,
            int[] crossoverIndices,
            int[] swapIndices,
            Iterator<Duo<Ind>> crossoverResults,
            Function<Duo<Ind>, Ind> childSelector
    ) {
        this.otherParent = otherParent;
        this.crossoverIndices = crossoverIndices;
        this.swapIndices = swapIndices;
        this.crossoverResults = crossoverResults;
        this.childSelector = childSelector;
    }

    @SuppressWarnings("unchecked")
    public <S extends Ind> S apply(int index, S individual) {
        if (ArrayUtils.contains(swapIndices, index)) {
            // We require that swapped trees
            // MUST be type compatible at the same index...
            return (S) otherParent.getOrThrow(index);
        }

        if (ArrayUtils.contains(crossoverIndices, index)) {
            // We require that swapped trees
            // MUST be type compatible at the same index...
            return (S) childSelector.apply(crossoverResults.next());
        }

        return individual;
    }
}
