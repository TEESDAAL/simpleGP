package gp.impl.individual.tree.non_terminals;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.tree_utils.TreeVisitorUnknownReturnType;
import util.Updater;
import util.sequence.impls.Quartet;
import util.sequence.Sequence;
import util.typed_function.TypedQuadFunction;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public final class QuaternaryNode<T, A, B, C, D, R> implements NonTerminal<
        T, R,
        QuaternaryNode<T, A, B, C, D, R>
> {
    private final String name;
    private final TypedQuadFunction<A, B, C, D, R> combiner;
    private final Node<T, A, ?> left;
    private final Node<T, B, ?> middleLeft;
    private final Node<T, C, ?> middleRight;
    private final Node<T, D, ?> right;
    private final int depth;
    private final int size;

    private QuaternaryNode(
            String name,
            TypedQuadFunction<A, B, C, D, R> combiner,
            Node<T, A, ?> left,
            Node<T, B, ?> middleLeft,
            Node<T, C, ?> middleRight,
            Node<T, D, ?> right
    ) {
        this.name = name;
        this.combiner = combiner;
        this.left = left;
        this.middleLeft = middleLeft;
        this.middleRight = middleRight;
        this.right = right;
        this.size = left.size()
                    + middleLeft.size()
                    + middleRight.size()
                    + right.size()
                    + 1;
        this.depth = Math.max(
                left.depth(), Math.max(
                        middleLeft.depth(),
                        Math.max(middleRight.depth(), right.depth())
                )
        ) + 1;
    }

    public static <T, A, B, C, D, R> QuaternaryNode<T, A, B, C, D, R> of(
            String name,
            TypedQuadFunction<A, B, C, D, R> combiner,
            Node<T, A, ?> left,
            Node<T, B, ?> middleLeft,
            Node<T, C, ?> middleRight,
            Node<T, D, ?> right
    ) {
        return new QuaternaryNode<>(
                name,
                combiner,
                left,
                middleLeft,
                middleRight,
                right
        );
    }

    @Override
    public Quartet<? extends Node<T, ?, ?>> children() {
        return Quartet.of(left, middleLeft, middleRight, right);
    }

    @Override
    public Optional<QuaternaryNode<T, A, B, C, D, R>> withChild(
            Node<T, ?, ?> child,
            int index
    ) {
        return switch (index) {
            case 0 -> child.castToReturnType(left.returnType()).map(
                    this::withLeft);
            case 1 ->
                    child.castToReturnType(middleLeft.returnType()).map(
                            this::withMiddleLeft);
            case 2 ->
                    child.castToReturnType(middleRight.returnType()).map(
                            this::withMiddleRight);
            case 3 -> child.castToReturnType(right.returnType()).map(
                    this::withRight);
            default -> Optional.empty();
        };
    }

    @Override
    public QuaternaryNode<T, A, B, C, D, R> withChildOrThrow(
            Node<T, ?, ?> child,
            int index
    ) {
        return switch (index) {
            case 0 -> this.withLeft(child.castToReturnTypeOrThrow(left.returnType()));
            case 1 -> this.withMiddleLeft(child.castToReturnTypeOrThrow(
                    middleLeft.returnType()
            ));
            case 2 -> this.withMiddleRight(child.castToReturnTypeOrThrow(
                    middleRight.returnType()
            ));
            case 3 -> this.withRight(child.castToReturnTypeOrThrow(
                    right.returnType()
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
                left.evaluate(terminals),
                middleLeft.evaluate(terminals),
                middleRight.evaluate(terminals),
                right.evaluate(terminals)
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
        return left;
    }

    public Node<T, B, ?> middleLeft() {
        return middleLeft;
    }

    public Node<T, C, ?> middleRight() {
        return middleRight;
    }

    public Node<T, D, ?> right() {
        return right;
    }

    public QuaternaryNode<T, A, B, C, D, R> withName(String newName) {
        return QuaternaryNode.of(
                newName,
                this.combiner,
                this.left,
                this.middleLeft,
                this.middleRight,
                this.right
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
                this.left,
                this.middleLeft,
                this.middleRight,
                this.right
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
                this.middleLeft,
                this.middleRight,
                this.right
        );
    }

    public QuaternaryNode<T, A, B, C, D, R> replaceLeft(
            Function<Node<T, A, ?>, Node<T, A, ?>> updater
    ) {
        return this.withLeft(updater.apply(this.left));
    }

    public QuaternaryNode<T, A, B, C, D, R> withMiddleLeft(
            Node<T, B, ?> newMiddleLeft
    ) {
        return QuaternaryNode.of(
                this.name,
                this.combiner,
                this.left,
                newMiddleLeft,
                this.middleRight,
                this.right
        );
    }

    public QuaternaryNode<T, A, B, C, D, R> replaceMiddleLeft(
            Function<Node<T, B, ?>, Node<T, B, ?>> updater
    ) {
        return this.withMiddleLeft(updater.apply(this.middleLeft));
    }

    public QuaternaryNode<T, A, B, C, D, R> withMiddleRight(
            Node<T, C, ?> newMiddleRight
    ) {
        return QuaternaryNode.of(
                this.name,
                this.combiner,
                this.left,
                this.middleLeft,
                newMiddleRight,
                this.right
        );
    }

    public QuaternaryNode<T, A, B, C, D, R> replaceMiddleRight(
            Function<Node<T, C, ?>, Node<T, C, ?>> updater
    ) {
        return this.withMiddleRight(updater.apply(this.middleRight));
    }

    public QuaternaryNode<T, A, B, C, D, R> withRight(Node<T, D, ?> newRight) {
        return QuaternaryNode.of(
                this.name,
                this.combiner,
                this.left,
                this.middleLeft,
                this.middleRight,
                newRight
        );
    }

    public QuaternaryNode<T, A, B, C, D, R> replaceRight(
            Function<Node<T, D, ?>, Node<T, D, ?>> updater
    ) {
        return this.withRight(updater.apply(this.right));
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
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || obj.getClass() != this.getClass()) {
            return false;
        }
        final var that = (QuaternaryNode<?, ?, ?, ?, ?, ?>) obj;
        return Objects.equals(this.name, that.name)
               && Objects.equals(this.combiner, that.combiner)
               && Objects.equals(this.left, that.left)
               && Objects.equals(this.middleLeft, that.middleLeft)
               && Objects.equals(this.middleRight, that.middleRight)
               && Objects.equals(this.right, that.right);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                name,
                combiner,
                left,
                middleLeft,
                middleRight,
                right
        );
    }

    @Override
    public String toString() {
        return "QuaternaryNode["
               + "name=" + name + ", "
               + "combiner=" + combiner + ", "
               + "left=" + left + ", "
               + "middleLeft=" + middleLeft + ", "
               + "middleRight=" + middleRight + ", "
               + "right=" + right + ']';
    }

}
