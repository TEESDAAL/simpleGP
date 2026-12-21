package gp.impl.individual.tree.non_terminals;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.tree_utils.TreeVisitorUnknownReturnType;
import util.Updater;
import util.sequence.Sequence;
import util.sequence.impls.Quartet;
import util.typed_function.TypedQuadFunction;

import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Function;

public final class QuaternaryNode<T, A, B, C, D, R> implements NonTerminal<
        T, R,
        QuaternaryNode<T, A, B, C, D, R>
> {
    record QuaternaryNodeKey<T, A, B, C, D, R>(
            String name,
            TypedQuadFunction<A, B, C, D, R> combiner,
            Node<T, A, ?> leftChild,
            Node<T, B, ?> middleLeftChild,
            Node<T, C, ?> middleRightChild,
            Node<T, D, ?> rightChild
    ) {}

    private static final WeakHashMap<
            QuaternaryNodeKey<?, ?, ?, ?, ?, ?>,
            QuaternaryNode<?, ?, ?, ?, ?, ?>
    > WEAK_CACHE = new WeakHashMap<>();

    private final String name;
    private final TypedQuadFunction<A, B, C, D, R> combiner;
    private final Node<T, A, ?> leftChild;
    private final Node<T, B, ?> middleLeftChild;
    private final Node<T, C, ?> middleRightChild;
    private final Node<T, D, ?> rightChild;
    private final int depth;
    private final int size;

    private final QuaternaryNodeKey<T, A, B, C, D, R> key;

    private QuaternaryNode(
            String name,
            TypedQuadFunction<A, B, C, D, R> combiner,
            Node<T, A, ?> leftChild,
            Node<T, B, ?> middleLeftChild,
            Node<T, C, ?> middleRightChild,
            Node<T, D, ?> rightChild,
            QuaternaryNodeKey<T, A, B, C, D, R> key
    ) {
        this.name = name;
        this.combiner = combiner;
        this.leftChild = leftChild;
        this.middleLeftChild = middleLeftChild;
        this.middleRightChild = middleRightChild;
        this.rightChild = rightChild;
        this.key = key;
        this.size = leftChild.size()
                    + middleLeftChild.size()
                    + middleRightChild.size()
                    + rightChild.size()
                    + 1;
        this.depth = Math.max(
                leftChild.depth(), Math.max(
                        middleLeftChild.depth(),
                        Math.max(middleRightChild.depth(), rightChild.depth())
                )
        ) + 1;
    }

    @SuppressWarnings("unchecked")
    public static <T, A, B, C, D, R> QuaternaryNode<T, A, B, C, D, R> of(
            String name,
            TypedQuadFunction<A, B, C, D, R> combiner,
            Node<T, A, ?> left,
            Node<T, B, ?> middleLeft,
            Node<T, C, ?> middleRight,
            Node<T, D, ?> right
    ) {
        final var key = new QuaternaryNodeKey<>(
                name,
                combiner,
                left,
                middleLeft,
                middleRight,
                right
        );
        return (QuaternaryNode<T, A, B, C, D, R>) WEAK_CACHE.computeIfAbsent(
                key,
                _ -> new QuaternaryNode<>(
                    name,
                    combiner,
                    left,
                    middleLeft,
                    middleRight,
                    right,
                    key
                )
        );
    }

    @Override
    public Quartet<? extends Node<T, ?, ?>> children() {
        return Quartet.of(
                leftChild,
                middleLeftChild,
                middleRightChild,
                rightChild
        );
    }

    @Override
    public Optional<QuaternaryNode<T, A, B, C, D, R>> withChild(
            Node<T, ?, ?> child,
            int index
    ) {
        return switch (index) {
            case 0 -> child.castToReturnType(leftChild.returnType()).map(
                    this::withLeft
            );
            case 1 -> child.castToReturnType(middleLeftChild.returnType()).map(
                    this::withMiddleLeft
            );
            case 2 -> child.castToReturnType(middleRightChild.returnType()).map(
                    this::withMiddleRight
            );
            case 3 -> child.castToReturnType(rightChild.returnType()).map(
                    this::withRight
            );
            default -> Optional.empty();
        };
    }

    @Override
    public QuaternaryNode<T, A, B, C, D, R> withChildOrThrow(
            Node<T, ?, ?> child,
            int index
    ) {
        return switch (index) {
            case 0 -> this.withLeft(child.castToReturnTypeOrThrow(
                    leftChild.returnType()
            ));
            case 1 -> this.withMiddleLeft(child.castToReturnTypeOrThrow(
                    middleLeftChild.returnType()
            ));
            case 2 -> this.withMiddleRight(child.castToReturnTypeOrThrow(
                    middleRightChild.returnType()
            ));
            case 3 -> this.withRight(child.castToReturnTypeOrThrow(
                    rightChild.returnType()
            ));
            default -> throw new IndexOutOfBoundsException(
                    "Index "
                    + index
                    + " is out of bounds for a"
                    + " quaternary tree, must be between 0 and 3."
            );
        };
    }

    @Override
    public Quartet<TypeToken<?>> inputTypes() {
        return combiner.inputTypes();
    }

    @SuppressWarnings("unchecked")
    @Override
    public R fromList(Sequence<?> list) {
        TypeAlignmentChecker.ensureTypesAlign(
                list,
                this.inputTypes()
        );
        return combiner.apply(
                (A) list.getOrThrow(0),
                (B) list.getOrThrow(1),
                (C) list.getOrThrow(2),
                (D) list.getOrThrow(3)
        );
    }

    @Override
    public R evaluate(T terminals) {
        return combiner.apply(
                leftChild.evaluate(terminals),
                middleLeftChild.evaluate(terminals),
                middleRightChild.evaluate(terminals),
                rightChild.evaluate(terminals)
        );
    }

    @Override
    public TypeToken<R> returnType() {
        return combiner.returnType();
    }

    @Override
    public QuaternaryNode<T, A, B, C, D, R> self() {
        return this;
    }

    @Override
    public <U> U visit(TreeVisitorUnknownReturnType<T, U> visitor) {
        return visitor.nonTerminal(this);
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
    public <NewR> Optional<QuaternaryNode<T, A, B, C, D, NewR>> castToReturnType(
            TypeToken<NewR> returnType
    ) {
        if (TypeAlignmentChecker.castIsSafe(
                this.returnType(),
                returnType
        )) {
            return Optional.of((QuaternaryNode<T, A, B, C, D, NewR>) this);
        }

        return Optional.empty();
    }

    @Override
    public String name() {
        return name;
    }

    public TypedQuadFunction<A, B, C, D, R> combiner() {
        return combiner;
    }

    public Node<T, A, ?> left() {
        return leftChild;
    }

    public Node<T, B, ?> middleLeft() {
        return middleLeftChild;
    }

    public Node<T, C, ?> middleRight() {
        return middleRightChild;
    }

    public Node<T, D, ?> right() {
        return rightChild;
    }

    public QuaternaryNode<T, A, B, C, D, R> withName(String newName) {
        return QuaternaryNode.of(
                newName,
                this.combiner,
                this.leftChild,
                this.middleLeftChild,
                this.middleRightChild,
                this.rightChild
        );
    }

    public QuaternaryNode<T, A, B, C, D, R> replaceName(Updater<String> updater) {
        return this.withName(updater.apply(this.name));
    }

    public <NewR> QuaternaryNode<T, A, B, C, D, NewR> withCombiner(
            TypedQuadFunction<A, B, C, D, NewR> newCombiner
    ) {
        return QuaternaryNode.of(
                this.name,
                newCombiner,
                this.leftChild,
                this.middleLeftChild,
                this.middleRightChild,
                this.rightChild
        );
    }

    public <NewR> QuaternaryNode<T, A, B, C, D, NewR> replaceCombiner(
            Function<
                    TypedQuadFunction<A, B, C, D, R>,
                    TypedQuadFunction<A, B, C, D, NewR>
            > updater
    ) {
        return this.withCombiner(updater.apply(this.combiner));
    }

    public QuaternaryNode<T, A, B, C, D, R> withLeft(Node<T, A, ?> newLeft) {
        return QuaternaryNode.of(
                this.name,
                this.combiner,
                newLeft,
                this.middleLeftChild,
                this.middleRightChild,
                this.rightChild
        );
    }

    public QuaternaryNode<T, A, B, C, D, R> replaceLeft(
            Function<Node<T, A, ?>, Node<T, A, ?>> updater
    ) {
        return this.withLeft(updater.apply(this.leftChild));
    }

    public QuaternaryNode<T, A, B, C, D, R> withMiddleLeft(
            Node<T, B, ?> newMiddleLeft
    ) {
        return QuaternaryNode.of(
                this.name,
                this.combiner,
                this.leftChild,
                newMiddleLeft,
                this.middleRightChild,
                this.rightChild
        );
    }

    public QuaternaryNode<T, A, B, C, D, R> replaceMiddleLeft(
            Function<Node<T, B, ?>, Node<T, B, ?>> updater
    ) {
        return this.withMiddleLeft(updater.apply(this.middleLeftChild));
    }

    public QuaternaryNode<T, A, B, C, D, R> withMiddleRight(
            Node<T, C, ?> newMiddleRight
    ) {
        return QuaternaryNode.of(
                this.name,
                this.combiner,
                this.leftChild,
                this.middleLeftChild,
                newMiddleRight,
                this.rightChild
        );
    }

    public QuaternaryNode<T, A, B, C, D, R> replaceMiddleRight(
            Function<Node<T, C, ?>, Node<T, C, ?>> updater
    ) {
        return this.withMiddleRight(updater.apply(this.middleRightChild));
    }

    public QuaternaryNode<T, A, B, C, D, R> withRight(Node<T, D, ?> newRight) {
        return QuaternaryNode.of(
                this.name,
                this.combiner,
                this.leftChild,
                this.middleLeftChild,
                this.middleRightChild,
                newRight
        );
    }

    public QuaternaryNode<T, A, B, C, D, R> replaceRight(
            Function<Node<T, D, ?>, Node<T, D, ?>> updater
    ) {
        return this.withRight(updater.apply(this.rightChild));
    }

    @SuppressWarnings("unchecked")
    @Override
    public <NewR> QuaternaryNode<T, A, B, C, D, NewR> castToReturnTypeOrThrow(
            TypeToken<NewR> returnType
    ) {
        TypeAlignmentChecker.ensureCastIsSafe(
                this.returnType(),
                returnType
        );
        return (QuaternaryNode<T, A, B, C, D, NewR>) this;
    }


    @Override
    public String toString() {
        return "QuaternaryNode["
               + "name=" + name + ", "
               + "combiner=" + combiner + ", "
               + "left=" + leftChild + ", "
               + "middleLeft=" + middleLeftChild + ", "
               + "middleRight=" + middleRightChild + ", "
               + "right=" + rightChild + ']';
    }
}
