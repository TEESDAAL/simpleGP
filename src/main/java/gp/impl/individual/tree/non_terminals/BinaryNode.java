package gp.impl.individual.tree.non_terminals;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.tree_utils.TreeVisitorUnknownReturnType;
import util.Preconditions;
import util.Updater;
import util.sequence.Sequence;
import util.sequence.impls.Duo;
import util.typed_function.TypedBiFunction;

import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

public final class BinaryNode<T, A, B, R> implements NonTerminal<
        T, R,
        BinaryNode<T, A, B, R>
> {
    private record BinaryNodeKey<T, A, B, R>(
            String name,
            TypedBiFunction<A, B, R> combiner,
            Node<T, A, ?> leftChild,
            Node<T, B, ?> rightChild
    ) {}
    private static final WeakHashMap<
            BinaryNodeKey<?, ?, ?, ?>,
            BinaryNode<?, ?, ?, ?>
    > WEAK_CACHE = new WeakHashMap<>();

    private final String name;
    private final TypedBiFunction<A, B, R> combiner;
    private final Node<T, A, ?> leftChild;
    private final Node<T, B, ?> rightChild;
    private final int depth;
    private final int size;

    private final BinaryNodeKey<T, A, B, R> key;

    private BinaryNode(
            String name,
            TypedBiFunction<A, B, R> combiner,
            Node<T, A, ?> leftChild,
            Node<T, B, ?> rightChild,
            BinaryNodeKey<T, A, B, R> key
    ) {
        this.name = name;
        this.combiner = combiner;
        this.leftChild = leftChild;
        this.rightChild = rightChild;
        this.key = key;
        this.depth = Math.max(leftChild.depth(), rightChild.depth()) + 1;
        this.size = leftChild.size() + rightChild.size() + 1;
    }

    @SuppressWarnings("unchecked")
    public static <T, A, B, R> BinaryNode<T, A, B, R> of(
            String name,
            TypedBiFunction<A, B, R> combiner,
            Node<T, A, ?> leftChild,
            Node<T, B, ?> rightChild
    ) {
        final var key = new BinaryNodeKey<>(name, combiner, leftChild, rightChild);
        return (BinaryNode<T, A, B, R>) WEAK_CACHE.computeIfAbsent(
                key,
                _ -> {
                    CACHE_HITS.update(i -> i + 1);
                    return new BinaryNode<>(
                            name,
                            combiner,
                            leftChild,
                            rightChild,
                            key
                    );
                }
        );
    }

    @Override
    public Duo<? extends Node<T, ?, ?>> children() {
        return Duo.of(leftChild, rightChild);
    }

    @Override
    public Optional<BinaryNode<T, A, B, R>> withChild(
            Node<T, ?, ?> child,
            int index
    ) {
        return switch (index) {
            case 0 -> child.castToReturnType(leftChild.returnType()).map(
                    this::withLeft
            );
            case 1 -> child.castToReturnType(rightChild.returnType()).map(
                    this::withRight
            );
            default -> Optional.empty();
        };
    }

    @Override
    public BinaryNode<T, A, B, R> withChildOrThrow(
            Node<T, ?, ?> child,
            int index
    ) {
        return switch (index) {
            case 0 ->
                    this.withLeft(child.castToReturnTypeOrThrow(
                            leftChild.returnType()));
            case 1 -> this.withRight(child.castToReturnTypeOrThrow(
                    rightChild.returnType()
            ));
            default -> throw new IndexOutOfBoundsException(
                    "Index "
                    + index
                    + " is out of bounds for a binary tree,"
                    + " must be either 0, or 1."
            );
        };
    }

    @Override
    public Duo<TypeToken<?>> inputTypes() {
        return combiner.inputTypes();
    }

    @SuppressWarnings("unchecked")
    @Override
    public R fromList(Sequence<?> inputList) {
        final Sequence<? extends TypeToken<?>> inputTypes = this.inputTypes();
        TypeAlignmentChecker.ensureTypesAlign(inputList, inputTypes);
        return combiner.apply(
                (A) inputList.getOrThrow(0),
                (B) inputList.getOrThrow(1)
        );
    }

    @Override
    public Stream<Node<T, ?, ?>> stream() {
        return Stream.concat(
                Stream.<Node<T, ?, ?>>of(this),
                Stream.of(leftChild, rightChild).flatMap(Node::stream)
        );
    }

    @Override
    public int depth() {
        return this.depth;
    }

    @Override
    public int size() {
        return this.size;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <NewR> Optional<BinaryNode<T, A, B, NewR>> castToReturnType(
            TypeToken<NewR> returnType
    ) {
        if (TypeAlignmentChecker.castIsSafe(
                this.returnType(),
                returnType
        )) {
            return Optional.of((BinaryNode<T, A, B, NewR>) this);
        }

        return Optional.empty();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <NewR> BinaryNode<T, A, B, NewR> castToReturnTypeOrThrow(
            TypeToken<NewR> returnType
    ) {
        TypeAlignmentChecker.ensureCastIsSafe(
                this.returnType(),
                returnType
        );
        return (BinaryNode<T, A, B, NewR>) this;
    }

    @Override
    public BinaryNode<T, A, B, R> self() {
        return this;
    }

    @Override
    public R evaluate(T terminals) {
        return this.combiner.apply(
                leftChild.evaluate(terminals),
                rightChild.evaluate(terminals)
        );
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public BinaryNode<T, A, B, R> withName(String newName) {
        return BinaryNode.of(
                newName,
                this.combiner,
                this.leftChild,
                this.rightChild
        );
    }

    @Override
    public TypeToken<R> returnType() {
        return this.combiner.returnType();
    }

    @Override
    public <U> U visit(TreeVisitorUnknownReturnType<T, U> visitor) {
        return visitor.nonTerminal(this);
    }

    public TypedBiFunction<A, B, R> combiner() {
        return combiner;
    }

    public <NewR> BinaryNode<T, A, B, NewR> withCombiner(
            TypedBiFunction<A, B, NewR> newCombiner
    ) {
        return BinaryNode.of(this.name, newCombiner, leftChild,
                             rightChild
        );
    }

    public <NewR> BinaryNode<T, A, B, NewR> replaceCombiner(
            Function<TypedBiFunction<A, B, R>, TypedBiFunction<A, B, NewR>> updater
    ) {
        return this.withCombiner(updater.apply(this.combiner));
    }

    public BinaryNode<T, A, B, R> withCombiner(
            BiFunction<A, B, R> newCombiner
    ) {
        return BinaryNode.of(
                this.name, TypedBiFunction.of(
                        newCombiner,
                        combiner.leftType(),
                        combiner.rightType(),
                        combiner.returnType()
                ), leftChild, rightChild
        );
    }

    @Override
    public BinaryNode<T, A, B, R> replaceName(Updater<String> updater) {
        return this.withName(updater.apply(this.name));
    }

    public Node<T, A, ?> left() {
        return leftChild;
    }

    public Node<T, B, ?> right() {
        return rightChild;
    }

    public BinaryNode<T, A, B, R> withLeft(Node<T, A, ?> newLeft) {
        return BinaryNode.of(
                this.name,
                this.combiner,
                newLeft,
                this.rightChild
        );
    }

    public BinaryNode<T, A, B, R> replaceLeft(
            Function<Node<T, A, ?>, Node<T, A, ?>> updater
    ) {
        return this.withLeft(updater.apply(this.leftChild));
    }

    public BinaryNode<T, A, B, R> withRight(Node<T, B, ?> newRight) {
        return BinaryNode.of(
                this.name,
                this.combiner,
                this.leftChild,
                newRight
        );
    }

    public BinaryNode<T, A, B, R> replaceRight(
            Function<Node<T, B, ?>, Node<T, B, ?>> updater
    ) {
        return this.withRight(updater.apply(this.rightChild));
    }

    @Override
    public String toString() {
        return "BinaryNode["
               + "name=" + name + ", "
               + "combiner=" + combiner + ", "
               + "left=" + leftChild + ", "
               + "right=" + rightChild
               + ']';
    }

    @SuppressWarnings("unchecked")
    public <NewA, NewB, NewR> BinaryNode<T, NewA, NewB, NewR> cast(
            TypeToken<NewA> leftInput,
            TypeToken<NewB> rightInput,
            TypeToken<NewR> returnType
    ) {
        Preconditions.ensureTrue(
                leftInput.isSubtypeOf(inputTypes().first()),
                leftInput
                + " must be a subtype of "
                + inputTypes().first()
                + " but isn't."
        );
        Preconditions.ensureTrue(
                rightInput.isSubtypeOf(inputTypes().second()),
                rightInput
                + " must be a subtype of "
                + inputTypes().second()
                + " but isn't."
        );
        Preconditions.ensureTrue(
                returnType.isSubtypeOf(this.returnType()),
                returnType
                + " must be a subtype of "
                + this.returnType()
                + " but isn't."
        );

        return (BinaryNode<T, NewA, NewB, NewR>) this;
    }
}
