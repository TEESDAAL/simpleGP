package gp.impl.genetic_operator.mutation;

import com.google.common.reflect.TypeToken;
import gp.core.individual.Individual;
import gp.core.initializer.TypedTerminal;
import gp.core.primitive_set.PrimitiveSet;
import gp.impl.genetic_operator.UnaryGeneticOperator;
import gp.impl.genetic_operator.crossover.CrossoverUtils;
import gp.impl.genetic_operator.crossover.ProbabilisticValidNodeCounter;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NodeCreator;
import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.Terminal;
import gp.impl.individual.tree.tree_utils.Path;
import gp.impl.individual.tree.tree_utils.Root;
import gp.impl.individual.tree.tree_utils.TreeVisitorUnknownReturnType;
import gp.impl.individual.tree.tree_utils.Zipper;
import gp.impl.selector.random.RandomSampler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.Repeat;
import util.random.RandomSource;
import util.sequence.impls.Solo;
import util.stream_util.StreamZipper;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public abstract class PointMutation<
        T, Out,
        P extends Individual<T, Out>,
        I extends Individual<T, Out>,
        Self extends PointMutation<T, Out, P, I, Self>
> extends UnaryGeneticOperator<
        P,
        Node<T, Out, ?>,
        Node<T, Out, ?>,
        I,
        Self
> {
    private static final Logger LOGGER = LoggerFactory.getLogger(
            PointMutation.class
    );

    private final PrimitiveSet<T> primitiveSet;
    private final TypeToken<Out> rootReturnType;
    private final int maxNumberOfTries;
    private final RandomSource random;
    private final ProbabilisticValidNodeCounter<T> nodeCounter;

    PointMutation(
            RandomSource random,
            PrimitiveSet<T> primitiveSet,
            TypeToken<Out> rootReturnType,
            MaxTries maxTries,
            ProbabilisticValidNodeCounter<T> nodeCounter
    ) {
        this.primitiveSet = primitiveSet;
        this.rootReturnType = rootReturnType;
        this.maxNumberOfTries = maxTries.maxTries();
        this.random = random;
        this.nodeCounter = nodeCounter;
    }


    @Override
    public Solo<Node<T, Out, ?>> produceUntracked(
            final Node<T, Out, ?> root
    ) {
        return Solo.of(Repeat.untilSuccess(
                maxNumberOfTries,
                _ -> attemptPointMutation(
                        random,
                        root,
                        nodeCounter
                )
        ).orElseGet(
                () -> {
                    LOGGER.atWarn()
                            .setMessage(
                                    "Point mutation {} failed after "
                                    + "{} tries, for node {}"
                            )
                            .addArgument(this)
                            .addArgument(maxNumberOfTries)
                            .addArgument(root)
                            .log();
                    return onFailure(root);
                }
        ));
    }

    private Optional<Node<T, Out, ?>> attemptPointMutation(
            RandomSource random,
            Node<T, Out, ?> root,
            ProbabilisticValidNodeCounter<T> nodeCounter
    ) {
        // Fails if there is no valid node to select,
        // or for the selected node there are no alternatives
        return CrossoverUtils.sampleZipperAtRandomMutationPoint(
                random,
                root,
                nodeCounter.chooseSampler()
        ).flatMap(this::performPointMutation);
    }

    private Optional<Node<T, Out, ?>> performPointMutation(
            Zipper<T, ?> zipper
    ) {
        final TypeToken<?> parentInputType = switch (zipper.context()) {
            case Root<T> _ -> this.rootReturnType;
            case Path<T> p -> p.parent().getChildOrThrow(p.indexInParent())
                    .returnType();
        };

        final Optional<
                ? extends Node<T, ?, ?>
        > pointReplacement = zipper.focus().visit(new TreeVisitorUnknownReturnType<>() {
            @Override
            public Optional<Terminal<T, ?>> terminal(Terminal<T, ?> terminal) {
                return RandomSampler.sample(
                        primitiveSet.terminalsOfType(parentInputType),
                        random
                ).map(TypedTerminal::toTerminal);
            }

            @Override
            public Optional<Node<T, ?, ?>> nonTerminal(
                    NonTerminal<T, ?, ?> nonTerminal
            ) {
                return sampleValidPointMutation(
                        nonTerminal, parentInputType
                );
            }
        });

        return pointReplacement
                .map(replacement -> zipper.replaceOrThrow(replacement)
                        .<Out>rebuildOrThrow(rootReturnType)
                );
    }

    private Optional<Node<T, ?, ?>> sampleValidPointMutation(
            NonTerminal<T, ?, ?> nonTerminal,
            TypeToken<?> parentInputType
    ) {
        final List<? extends TypeToken<?>> childReturnTypes = nonTerminal.children()
                .stream()
                .map(Node::returnType)
                .toList();

        final Iterator<? extends Node<T, ?, ?>> children = nonTerminal.children()
                .iterator();

        return RandomSampler.sample(
                random,
                Arrays.stream(primitiveSet.validNonTerminals(parentInputType))
                        .filter(nonTerm -> StreamZipper.zipOrThrow(
                                        nonTerm.function().inputTypes().stream(),
                                        childReturnTypes.stream(),
                                        TypeToken::isSupertypeOf
                                ).allMatch(b -> b)
                        ).toList()
        ).map(n -> n.function().toNode(
                n.name(),
                new NodeCreator<T>() {
                    @Override
                    public <R> Optional<Node<T, R, ?>> createNode(
                            TypeToken<R> returnType
                    ) {

                        // Has to match because of the filter above
                        return Optional.of(
                                children.next()
                                        .castToReturnType(returnType)
                                        .get()
                        );
                    }
                }
        ).orElseThrow(() -> new IllegalStateException("Should be impossible to fail")));
    }

    protected Node<T, Out, ?> onFailure(Node<T,Out,?> root) {
        throw new IllegalStateException("Failed to perform point mutation");
    }

    @Override
    public String toString() {
        return "PointMutation["
                + "primitiveSet: " + this.primitiveSet + ", "
                + "rootReturnType: " + this.rootReturnType + ", "
                + "maxTries: " + this.maxNumberOfTries
                + "]";
    }
}
