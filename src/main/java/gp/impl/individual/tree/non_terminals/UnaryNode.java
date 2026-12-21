package gp.impl.individual.tree.non_terminals;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.tree_utils.TreeVisitorUnknownReturnType;
import util.Updater;
import util.sequence.Sequence;
import util.sequence.impls.Solo;
import util.typed_function.TypedFunction;

import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Function;

public final class UnaryNode<T, A, R> implements NonTerminal<
        T, R, UnaryNode<T, A, R>
> {
    private record UnaryNodeKey<T, A, R>(
            String name,
            TypedFunction<A, R> function,
            Node<T, A, ?> input
    ) {}

    private static final WeakHashMap<
            UnaryNodeKey<?, ?, ?>,
            UnaryNode<?, ?, ?>
    > WEAK_CACHE = new WeakHashMap<>();

    private final String name;
    private final TypedFunction<A, R> combiner;
    private final Node<T, A, ?> input;
    private final int depth;
    private final int size;

    private final UnaryNodeKey<T, A, R> key;

    private UnaryNode(
            String name,
            TypedFunction<A, R> combiner,
            Node<T, A, ?> input,
            UnaryNodeKey<T, A, R> key
    ) {
        this.name = name;
        this.combiner = combiner;
        this.input = input;
        this.depth = input.depth() + 1;
        this.size = input.size() + 1;
        this.key = key;
    }

    @SuppressWarnings("unchecked")
    public static <T, A, R> UnaryNode<T, A, R> of(
            String name,
            TypedFunction<A, R> combiner,
            Node<T, A, ?> input
    ) {
        final var key = new UnaryNodeKey<>(name, combiner, input);
        return (UnaryNode<T, A, R>) WEAK_CACHE.computeIfAbsent(
                key,
                _ -> {
                    CACHE_HITS.update(i -> i + 1);
                    return new UnaryNode<>(name, combiner, input, key);
                }
        );
    }

    @Override
    public Solo<Node<T, ?, ?>> children() {
        return Solo.of(input);
    }

    @Override
    public Optional<UnaryNode<T, A, R>> withChild(
            Node<T, ?, ?> child,
            int index
    ) {
        if (index != 0 || !TypeAlignmentChecker.castIsSafe(
                combiner.inputType(),
                child.returnType()
        )) {
            return Optional.empty();
        }
        return Optional.of(this.withInput(
               child.<A>castToReturnTypeOrThrow(combiner.inputType())
        ));
    }

    @Override
    public UnaryNode<T, A, R> withChildOrThrow(
            Node<T, ?, ?> child,
            int index
    ) {
        if (index != 0) {
            throw new IndexOutOfBoundsException(
                    "Index "
                    + index
                    + " is out of bounds for a unary tree, must be 0."
            );
        }
        TypeAlignmentChecker.ensureCastIsSafe(
                child.returnType(),
                combiner.inputType()
        );

        return this.withInput(
                child.<A>castToReturnTypeOrThrow(combiner.inputType())
        );
    }

    @Override
    public Solo<TypeToken<?>> inputTypes() {
        return combiner.inputTypes();
    }

    @SuppressWarnings("unchecked")
    @Override
    public R fromList(Sequence<?> list) {
        TypeAlignmentChecker.ensureTypesAlign(
                list, this.inputTypes()
        );
        //noinspection unchecked
        return combiner.apply((A) list.getOrThrow(0));
    }

    @Override
    public int depth() {
        return depth;
    }

    @Override
    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <NewR> Optional<UnaryNode<T, A, NewR>> castToReturnType(
            TypeToken<NewR> returnType
    ) {
        if (TypeAlignmentChecker.castIsSafe(
                this.returnType(),
                returnType
        )) {
            return Optional.of((UnaryNode<T, A, NewR>) this);
        }

        return Optional.empty();
    }

    @Override
    public UnaryNode<T, A, R> self() {
        return this;
    }

    @Override
    public R evaluate(T terminals) {
        return this.combiner.apply(this.input.evaluate(terminals));
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public TypeToken<R> returnType() {
        return combiner.returnType();
    }

    @Override
    public <U> U visit(TreeVisitorUnknownReturnType<T, U> visitor) {
        return visitor.nonTerminal(this);
    }

    public TypedFunction<A, R> combiner() {
        return combiner;
    }

    public Node<T, A, ?> input() {
        return input;
    }

    public UnaryNode<T, A, R> withName(String newName) {
        return UnaryNode.of(newName, this.combiner, this.input);
    }

    public UnaryNode<T, A, R> replaceName(Updater<String> updater) {
        return this.withName(updater.apply(this.name));
    }

    public <NewR> UnaryNode<T, A, NewR> withCombiner(
            TypedFunction<A, NewR> newCombiner
    ) {
        return UnaryNode.of(this.name, newCombiner, this.input);
    }

    public <NewR> UnaryNode<T, A, NewR> replaceCombiner(
            Function<TypedFunction<A, R>, TypedFunction<A, NewR>> updater
    ) {
        return this.withCombiner(updater.apply(this.combiner));
    }

    public UnaryNode<T, A, R> withInput(Node<T, A, ?> newInput) {
        return UnaryNode.of(this.name, this.combiner, newInput);
    }

    public UnaryNode<T, A, R> replaceInput(
            Function<Node<T, A, ?>, Node<T, A, ?>> updater
    ) {
        return this.withInput(updater.apply(this.input));
    }

    @SuppressWarnings("unchecked")
    @Override
    public <NewR> UnaryNode<T, A, NewR> castToReturnTypeOrThrow(
            TypeToken<NewR> returnType
    ) {
        TypeAlignmentChecker.ensureCastIsSafe(
                this.returnType(),
                returnType
        );
        return (UnaryNode<T, A, NewR>) this;
    }
}
