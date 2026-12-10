package gp.impl.genetic_operator.multitree;

import com.google.common.reflect.TypeToken;
import gp.core.primitive_set.PrimitiveSet;
import gp.impl.genetic_operator.SimpleGeneticOperator;
import gp.impl.genetic_operator.UnaryGeneticOperator;
import gp.impl.genetic_operator.mutation.SingleTreeSubtreeMutation;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.genetic_operator.unit.NumberOfMutations;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.lineage.Lineage;
import gp.impl.individual.multitree.MultiTreeIndividual;
import util.EvilFunction;
import util.Preconditions;
import util.Tuple;
import util.random.RandomSource;
import util.sequence.Sequence;
import util.sequence.impls.Solo;

import java.util.List;
import java.util.function.BiFunction;

import static gp.impl.genetic_operator.multitree.MSwapNCrossover.selectIndependentIndices;


interface MutationSuppler<T> {
    <R> SingleTreeSubtreeMutation<T, R> getMutation(TypeToken<R> returnType);
}
public class NSubtreeMutation<
        T,
        Trees extends Tuple<SingleTreeIndividual<?, ?>, Trees>,
        I extends MultiTreeIndividual<Trees, I>
> extends UnaryGeneticOperator<
                I, Trees, Trees, I,
                NSubtreeMutation<T, Trees, I>
> implements SimpleGeneticOperator<I> {

    private final RandomSource random;
    private final MutationSuppler<T> mutation;
    private final int nMutations;
    private final BiFunction<Trees, Lineage, I> constructor;
    private final List<TypeToken<?>> rootReturnTypesForTrees;


    public NSubtreeMutation(
            RandomSource random,
            MaxDepth maxDepth,
            MaxTries maxTries,
            NumberOfMutations numberOfMutations,
            BiFunction<Trees, Lineage, I> constructor,
            PrimitiveSet<T> primitiveSet,
            List<TypeToken<?>> rootReturnTypesForTrees
    ) {
        this.random = random;
        this.nMutations = numberOfMutations.numberOfMutations();
        this.constructor = constructor;
        this.rootReturnTypesForTrees = rootReturnTypesForTrees;
        this.mutation = new MutationSuppler<>() {
            @Override
            public <R> SingleTreeSubtreeMutation<T, R> getMutation(
                    TypeToken<R> returnType
            ) {
                return new SingleTreeSubtreeMutation<>(
                        random,
                        primitiveSet,
                        maxDepth,
                        maxTries,
                        returnType
                );
            }
        };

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
        return Solo.of(parent.map(new EvilFunction<>() {
            enum SharedGenericType {}

            final int mutationsPerformed = 0;
            @SuppressWarnings("unchecked")
            @Override
            public <S extends SingleTreeIndividual<?, ?>> S apply(
                    int index,
                    S parentTree
            ) {
                final TypeToken<?> rootReturnType = rootReturnTypesForTrees.get(index);
                Preconditions.ensureTrue(
                        parentTree.tree().returnType()
                                .isSubtypeOf(rootReturnType),
                        () -> "Given individual "
                              + parent.getOrThrow(index)
                              + " is not compatible with root type"
                              + rootReturnType
                );
                if (mutationIndices[mutationsPerformed] != index) {
                    return parentTree;
                }
                // We don't know what the true root return type is
                // just that it is compatible with type of the root return type...
                final SingleTreeIndividual<T, SharedGenericType> typedParent
                        = (SingleTreeIndividual<T, SharedGenericType>) parentTree;
                final TypeToken<SharedGenericType> typedTypeToken
                        = (TypeToken<SharedGenericType>) rootReturnType;

                // We have a singleTree individual that is type compatible
                // with the parent one so surely it is safe to cast
                return (S) mutation.getMutation(typedTypeToken)
                        .produce(
                                typedParent
                        ).getOrThrow(0);
            }
        }));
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
