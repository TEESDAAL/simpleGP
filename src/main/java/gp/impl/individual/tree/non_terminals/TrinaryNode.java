package gp.impl.individual.tree.non_terminals;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.tree_utils.TreeVisitorUnknownReturnType;
import util.Updater;
import util.sequence.Sequence;
import util.sequence.impls.Trio;
import util.typed_function.TypedTriFunction;

import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Function;

public final class TrinaryNode<T, A, B, C, R> implements NonTerminal<
        T, R,
        TrinaryNode<T, A, B, C, R>
> {
    private record TrinaryNodeKey<T, A, B, C, R>(
            String name,
            TypedTriFunction<A,B,C,R> combiner,
            Node<T, A, ?> leftChild,
            Node<T, B, ?> middleChild,
            Node<T, C, ?> rightChild
    ) {}
    private static final WeakHashMap<
            TrinaryNodeKey<?, ?, ?, ?, ?>,
            TrinaryNode<?, ?, ?, ?, ?>
    > WEAK_CACHE = new WeakHashMap<>();

    private final String name;
    private final TypedTriFunction<A, B, C, R> combiner;
    private final Node<T, A, ?> leftChild;
    private final Node<T, B, ?> middleChild;
    private final Node<T, C, ?> rightChild;
    private final int size;
    private final int depth;

    private final TrinaryNodeKey<T, A, B, C, R> key;

    TrinaryNode(
            String name,
            TypedTriFunction<A, B, C, R> combiner,
            Node<T, A, ?> leftChild,
            Node<T, B, ?> middleChild,
            Node<T, C, ?> rightChild,
            TrinaryNodeKey<T, A, B, C, R> key
    ) {
        this.name = name;
        this.combiner = combiner;
        this.leftChild = leftChild;
        this.middleChild = middleChild;
        this.rightChild = rightChild;
        this.key = key;
        this.size = leftChild.size() + middleChild.size() + rightChild.size() + 1;
        this.depth = Math.max(
                leftChild.depth(),
                Math.max(middleChild.depth(), rightChild.depth())
        ) + 1;
    }

    @SuppressWarnings("unchecked")
    public static <A, R, B, C, T> TrinaryNode<T, A, B, C, R> of(
            String name,
            TypedTriFunction<A, B, C, R> combiner,
            Node<T, A, ?> leftChild,
            Node<T, B, ?> middleChild,
            Node<T, C, ?> rightChild
    ) {
        final var key = new TrinaryNodeKey<>(name, combiner, leftChild, middleChild, rightChild);
        return (TrinaryNode<T, A, B, C, R>) WEAK_CACHE.computeIfAbsent(
                key,
                // unused to avoid cast
                _ -> {
                    CACHE_HITS.update(i -> i + 1);

                    return new TrinaryNode<>(
                            name,
                            combiner,
                            leftChild,
                            middleChild,
                            rightChild,
                            key
                    );
                }
        );
    }

    @Override
    public Trio<Node<T, ?, ?>> children() {
        return Trio.of(leftChild, middleChild, rightChild);
    }

    @Override
    public Optional<TrinaryNode<T, A, B, C, R>> withChild(
            Node<T, ?, ?> child,
            int index
    ) {
        return switch (index) {
            case 0 -> child.castToReturnType(leftChild.returnType()).map(
                    this::withLeft);
            case 1 -> child.castToReturnType(middleChild.returnType()).map(
                    this::withMiddle);
            case 2 -> child.castToReturnType(rightChild.returnType()).map(
                    this::withRight);
            default -> Optional.empty();
        };
    }

    @Override
    public TrinaryNode<T, A, B, C, R> withChildOrThrow(
            Node<T, ?, ?> child,
            int index
    ) {
        return switch (index) {
            case 0 -> this.withLeft(child.castToReturnTypeOrThrow(
                    leftChild.returnType()));
            case 1 -> this.withMiddle(child.castToReturnTypeOrThrow(
                    middleChild.returnType()
            ));
            case 2 -> this.withRight(child.castToReturnTypeOrThrow(
                    rightChild.returnType()
            ));
            default -> throw new IndexOutOfBoundsException(
                    "Index "
                    + index
                    + " is out of bounds for a trinary tree, must be between 0 and 2."
            );
        };
    }

    @Override
    public Trio<TypeToken<?>> inputTypes() {
        return combiner.inputTypes();
    }

    @SuppressWarnings("unchecked")
    @Override
    public R fromList(Sequence<?> list) {
        TypeAlignmentChecker.ensureTypesAlign(
                list, this.inputTypes()
        );
        return combiner.apply(
                (A) list.getOrThrow(0),
                (B) list.getOrThrow(1),
                (C) list.getOrThrow(2)
        );
    }


    @Override
    public R evaluate(T terminals) {
        return combiner.apply(
                leftChild.evaluate(terminals),
                middleChild.evaluate(terminals),
                rightChild.evaluate(terminals)
        );
    }

    @Override
    public TypeToken<R> returnType() {
        return combiner.returnType();
    }

    @Override
    public TrinaryNode<T, A, B, C, R> self() {
        return this;
    }

    @Override
    public <U> U visit(TreeVisitorUnknownReturnType<T, U> visitor) {
        return visitor.nonTerminal(this);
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
    public <NewR> Optional<TrinaryNode<T, A, B, C, NewR>> castToReturnType(
            TypeToken<NewR> returnType
    ) {
        if (TypeAlignmentChecker.castIsSafe(
                this.returnType(),
                returnType
        )) {
            return Optional.of((TrinaryNode<T, A, B, C, NewR>) this);
        }

        return Optional.empty();
    }

    @Override
    public String name() {
        return name;
    }

    public TypedTriFunction<A, B, C, R> combiner() {
        return combiner;
    }

    public Node<T, A, ?> left() {
        return leftChild;
    }

    public Node<T, B, ?> middle() {
        return middleChild;
    }

    public Node<T, C, ?> right() {
        return rightChild;
    }

    public TrinaryNode<T, A, B, C, R> withName(String newName) {
        return TrinaryNode.of(
                newName,
                this.combiner,
                this.leftChild,
                this.middleChild,
                this.rightChild
        );
    }

    public TrinaryNode<T, A, B, C, R> replaceName(Updater<String> updater) {
        return this.withName(updater.apply(this.name));
    }

    public <NewR> TrinaryNode<T, A, B, C, NewR> withCombiner(
            TypedTriFunction<A, B, C, NewR> newCombiner
    ) {
        return TrinaryNode.of(
                this.name,
                newCombiner,
                this.leftChild,
                this.middleChild,
                this.rightChild
        );
    }

    public <NewR> TrinaryNode<T, A, B, C, NewR> replaceCombiner(
            Function<
                    TypedTriFunction<A, B, C, R>,
                    TypedTriFunction<A, B, C, NewR>
                    > updater
    ) {
        return this.withCombiner(updater.apply(this.combiner));
    }

    public TrinaryNode<T, A, B, C, R> withLeft(Node<T, A, ?> newLeft) {
        return TrinaryNode.of(
                this.name,
                this.combiner,
                newLeft,
                this.middleChild,
                this.rightChild
        );
    }

    public TrinaryNode<T, A, B, C, R> replaceLeft(
            Function<Node<T, A, ?>, Node<T, A, ?>> updater
    ) {
        return this.withLeft(updater.apply(this.leftChild));
    }

    public TrinaryNode<T, A, B, C, R> withMiddle(Node<T, B, ?> newMiddle) {
        return TrinaryNode.of(
                this.name,
                this.combiner,
                this.leftChild,
                newMiddle,
                this.rightChild
        );
    }

    public TrinaryNode<T, A, B, C, R> replaceMiddle(
            Function<Node<T, B, ?>, Node<T, B, ?>> updater
    ) {
        return this.withMiddle(updater.apply(this.middleChild));
    }

    public TrinaryNode<T, A, B, C, R> withRight(Node<T, C, ?> newRight) {
        return TrinaryNode.of(
                this.name,
                this.combiner,
                this.leftChild,
                this.middleChild,
                newRight
        );
    }

    public TrinaryNode<T, A, B, C, R> replaceRight(
            Function<Node<T, C, ?>, Node<T, C, ?>> updater
    ) {
        return this.withRight(updater.apply(this.rightChild));
    }

    @SuppressWarnings("unchecked")
    @Override
    public <NewR> TrinaryNode<T, A, B, C, NewR> castToReturnTypeOrThrow(
            TypeToken<NewR> returnType
    ) {
        TypeAlignmentChecker.ensureCastIsSafe(
                this.returnType(),
                returnType
        );
        return (TrinaryNode<T, A, B, C, NewR>) this;
    }

    @Override
    public String toString() {
        return "TrinaryNode["
               + "name=" + name + ", "
               + "combiner=" + combiner + ", "
               + "left=" + leftChild + ", "
               + "middle=" + middleChild + ", "
               + "right=" + rightChild + ']';
    }

}
