package gp.impl.individual.tree.tree_utils;

import com.google.common.reflect.TypeToken;
import gp.impl.genetic_operator.crossover.PathToNode;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.Terminal;
import gp.impl.individual.tree.non_terminals.BinaryNode;
import gp.impl.individual.tree.non_terminals.QuaternaryNode;
import gp.impl.individual.tree.non_terminals.TrinaryNode;
import gp.impl.individual.tree.non_terminals.UnaryNode;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;


public interface Zipper<T, N extends Node<T, ?, ?>> {
    static <T, N extends Node<T, ?, ?>> Zipper<T, N> of(N root) {
        return new ImmutableZipper<>(root, Context.root());
    }

    static <T> Zipper<T, ?> fromPathOrThrow(
            Node<T, ?, ?> node,
            PathToNode path
    ) {
        return buildZipper(node, path, 0, Context.root()).orElseThrow(
                () -> new IllegalArgumentException("Path "
                                                   + path
                                                   + " is not valid for node "
                                                   + node));
    }

    static <T> Optional<Zipper<T, ?>> fromPath(
            Node<T, ?, ?> node,
            PathToNode path
    ) {
        return buildZipper(node, path, 0, Context.root());
    }

    private static <T> Optional<Zipper<T, ?>> buildZipper(
            Node<T, ?, ?> node,
            PathToNode path,
            int pathIndex,
            Context<T> previousContext
    ) {
        if (pathIndex == path.path().size()) {
            return Optional.of(new ImmutableZipper<>(
                    node,
                                                     previousContext
            ));
        }

        final int childIndex = path.path().get(pathIndex);

        return node.visit(new TreeVisitorUnknownReturnType<>() {
            @Override
            public Optional<Zipper<T, ?>> terminal(Terminal<T, ?> terminal) {
                return Optional.empty();
            }

            @Override
            public Optional<Zipper<T, ?>> nonTerminal(
                    NonTerminal<T, ?, ?> nonTerminal
            ) {
                return nonTerminal.children().get(childIndex).flatMap(
                        child -> buildZipper(
                                child,
                                path,
                                pathIndex + 1,
                                Context.path(
                                        nonTerminal,
                                        childIndex,
                                        previousContext
                                )
                        ));
            }
        });
    }

    Node<T, ?, ?> focus();

    Context<T> context();

    Optional<Zipper<T, ?>> down(int index);

    Optional<Zipper<T, ?>> up();

    Optional<Zipper<T, ?>> left();

    Optional<Zipper<T, ?>> right();

    <NewNode extends Node<T, ?, ?>> Optional<Zipper<T, NewNode>> replace(
            NewNode replacement
    );

    <NewNode extends Node<T, ?, ?>> Optional<Zipper<T, NewNode>> modify(
            Function<N, NewNode> f
    );

    default Zipper<T, ?> downOrThrow(int index) {
        return this.down(index).orElseThrow(() -> switch (focus()) {
            case Terminal<?, ?> _ ->
                    new UnsupportedOperationException(
                            "Focus is a terminal, cannot descend");
            case NonTerminal<?, ?, ?> nt ->
                    new IndexOutOfBoundsException("Index "
                                                  + index
                                                  + " out of bounds for node with "
                                                  + nt.children().size()
                                                  + " children.");
        });
    }

    default Zipper<T, ?> upOrThrow() {
        return this.up().orElseThrow(() -> new IllegalStateException(
                "Focus is the root, cannot ascend"));
    }

    default Zipper<T, ?> leftOrThrow() {
        return this.left().orElseThrow(() -> new NoSuchElementException(
                "Focus has no left sibling"));
    }

    default Zipper<T, ?> rightOrThrow() {
        return this.right().orElseThrow(() -> new NoSuchElementException(
                "Focus has no right sibling"));
    }

    default <NewNode extends Node<T, ?, ?>> Zipper<T, NewNode> replaceOrThrow(
            NewNode replacement
    ) {
        return this.replace(replacement).orElseThrow(() -> new IllegalArgumentException(
                "Node returning "
                + replacement.returnType()
                + " is not accepted at this position"));
    }

    default <NewNode extends Node<T, ?, ?>> Zipper<T, NewNode> modifyOrThrow(
            Function<N, NewNode> f
    ) {
        return this.modify(f).orElseThrow(() -> new IllegalArgumentException(
                "Updated node is not accepted at this position"));
    }

    Optional<Zipper<T, Terminal<T, ?>>> intoTerminal();

    Optional<Zipper<T, NonTerminal<T, ?, ?>>> intoNonTerminal();

    Optional<Zipper<T, UnaryNode<T, ?, ?>>> intoUnaryNode();

    Optional<Zipper<T, BinaryNode<T, ?, ?, ?>>> intoBinaryNode();

    Optional<Zipper<T, TrinaryNode<T, ?, ?, ?, ?>>> intoTrinaryNode();

    Optional<Zipper<T, QuaternaryNode<T, ?, ?, ?, ?, ?>>> intoQuaternaryNode();

    default Zipper<T, Terminal<T, ?>> intoTerminalOrThrow() {
        return this.intoTerminal().orElseThrow(() -> new IllegalCallerException(
                "Focus is not a terminal, is: "
                + focus().getClass().getName()));
    }

    default Zipper<T, NonTerminal<T, ?, ?>> intoNonTerminalOrThrow() {
        return this.intoNonTerminal().orElseThrow(() -> new IllegalCallerException(
                "Focus is not a non-terminal, is: "
                + focus().getClass().getName()));
    }

    default Zipper<T, UnaryNode<T, ?, ?>> intoUnaryNodeOrThrow() {
        return this.intoUnaryNode().orElseThrow(() -> new IllegalCallerException(
                "Focus is not a UnaryNode, is:"
                + focus().getClass().getName()));
    }

    default Zipper<T, BinaryNode<T, ?, ?, ?>> intoBinaryNodeOrThrow() {
        return this.intoBinaryNode().orElseThrow(() -> new IllegalCallerException(
                "Focus is not a BinaryNode, is:"
                + focus().getClass().getName()));
    }

    default Zipper<T, TrinaryNode<T, ?, ?, ?, ?>> intoTrinaryNodeOrThrow() {
        return this.intoTrinaryNode().orElseThrow(() -> new IllegalCallerException(
                "Focus is not a TrinaryNode, is:"
                + focus().getClass().getName()));
    }

    default Zipper<T, QuaternaryNode<T, ?, ?, ?, ?, ?>> intoQuaternaryNodeOrThrow() {
        return this.intoQuaternaryNode().orElseThrow(() -> new IllegalCallerException(
                "Focus is not a QuaternaryNode, is:"
                + focus().getClass().getName()));
    }

    Zipper<T, ?> toRoot();

    Node<T, ?, ?> rebuild();

    <R> Optional<? extends Node<T, R, ?>> rebuild(TypeToken<R> returnType);

    <R> Node<T, R, ?> rebuildOrThrow(TypeToken<R> returnType);
}

record ImmutableZipper<T, N extends Node<T, ?, ?>>(
        N focus, Context<T> context
) implements Zipper<T, N> {

    @Override
    public Optional<Zipper<T, ?>> down(int index) {
        return this.focus.visit(new TreeVisitorUnknownReturnType<>() {
            @Override
            public Optional<Zipper<T, ?>> terminal(Terminal<T, ?> term) {
                return Optional.empty();
            }

            @Override
            public Optional<Zipper<T, ?>> nonTerminal(NonTerminal<T, ?, ?> nonTerm) {
                return nonTerm.children().get(index).map(child -> new ImmutableZipper<>(
                        child,
                        new Path<>(
                                nonTerm,
                                index,
                                context
                        )
                ));
            }
        });
    }

    @Override
    public Optional<Zipper<T, ?>> up() {
        return switch (context) {
            case Root<T> _ -> Optional.empty();
            case Path<T> p -> Optional.of(new ImmutableZipper<>(
                    applyUpdatesAndGetParent(p),
                    p.up()
            ));
        };
    }

    @Override
    public Optional<Zipper<T, ?>> left() {
        return sibling(-1);
    }

    @Override
    public Optional<Zipper<T, ?>> right() {
        return sibling(+1);
    }

    @Override
    public <NewN extends Node<T, ?, ?>> Optional<Zipper<T, NewN>> replace(
            NewN replacement
    ) {
        return switch (context) {
            case Root<T> _ -> Optional.of(new ImmutableZipper<>(
                    replacement,
                    context
            ));
            case Path<T>(NonTerminal<T, ?, ?> parent, int index, _) -> {
                final TypeToken<?> expected = parent.inputTypes().getOrThrow(
                        index
                );
                if (!expected.wrap().isSupertypeOf(replacement.returnType().wrap())) {
                    yield Optional.empty();
                }
                yield Optional.of(new ImmutableZipper<>(
                        replacement,
                        context
                ));
            }
        };
    }

    @Override
    public <NewNode extends Node<T, ?, ?>> Optional<Zipper<T, NewNode>> modify(
            Function<N, NewNode> f
    ) {
        return replace(f.apply(focus));
    }

    @SuppressWarnings("unchecked")
    @Override
    public Optional<Zipper<T, NonTerminal<T, ?, ?>>> intoNonTerminal() {
        return switch (focus) {
            case Terminal<?, ?> _ -> Optional.empty();
            case NonTerminal<?, ?, ?> _ ->
                    Optional.of((Zipper<T, NonTerminal<T, ?, ?>>) this);
        };
    }

    @SuppressWarnings("unchecked")
    @Override
    public Optional<Zipper<T, UnaryNode<T, ?, ?>>> intoUnaryNode() {
        return switch (focus) {
            case UnaryNode<?, ?, ?> _ ->
                    Optional.of((Zipper<T, UnaryNode<T, ?, ?>>) this);
            default -> Optional.empty();
        };
    }

    @SuppressWarnings("unchecked")
    @Override
    public Optional<Zipper<T, BinaryNode<T, ?, ?, ?>>> intoBinaryNode() {
        return switch (focus) {
            case BinaryNode<?, ?, ?, ?> _ ->
                    Optional.of((Zipper<T, BinaryNode<T, ?, ?, ?>>) this);
            default -> Optional.empty();
        };
    }

    @SuppressWarnings("unchecked")
    @Override
    public Optional<Zipper<T, TrinaryNode<T, ?, ?, ?, ?>>> intoTrinaryNode() {
        return switch (focus) {
            case TrinaryNode<?, ?, ?, ?, ?> _ -> Optional.of(
                    (Zipper<T, TrinaryNode<T, ?, ?, ?, ?>>) this
            );
            default -> Optional.empty();
        };
    }

    @SuppressWarnings("unchecked")
    @Override
    public Optional<Zipper<T, QuaternaryNode<T, ?, ?, ?, ?, ?>>> intoQuaternaryNode() {
        return switch (focus) {
            case QuaternaryNode<?, ?, ?, ?, ?, ?> _ -> Optional.of(
                    (Zipper<T, QuaternaryNode<T, ?, ?, ?, ?, ?>>) this
            );
            default -> Optional.empty();
        };
    }

    @SuppressWarnings("unchecked")
    @Override
    public Zipper<T, NonTerminal<T, ?, ?>> intoNonTerminalOrThrow() {
        return switch (focus) {
            case Terminal<?, ?> _ -> throw new IllegalStateException(
                    "Focus was a terminal"
            );
            case NonTerminal<?, ?, ?> _ ->
                    (Zipper<T, NonTerminal<T, ?, ?>>) this;
        };
    }

    @SuppressWarnings("unchecked")
    @Override
    public Optional<Zipper<T, Terminal<T, ?>>> intoTerminal() {
        return switch (focus) {
            case Terminal<?, ?> _ -> Optional.of(
                    (Zipper<T, Terminal<T, ?>>) this
            );
            case NonTerminal<?, ?, ?> _ -> Optional.empty();
        };
    }

    @SuppressWarnings("unchecked")
    @Override
    public Zipper<T, Terminal<T, ?>> intoTerminalOrThrow() {
        return switch (focus) {
            case Terminal<?, ?> _ -> (Zipper<T, Terminal<T, ?>>) this;
            case NonTerminal<?, ?, ?> _ -> throw new IllegalStateException(
                    "Focus was a non-terminal"
            );
        };
    }

    @Override
    public Zipper<T, ?> toRoot() {
        Zipper<T, ?> z = this;
        for (Optional<Zipper<T, ?>> next = z.up(); next.isPresent(); next = z.up()) {
            z = next.get();
        }
        return z;
    }

    @Override
    public Node<T, ?, ?> rebuild() {
        return this.toRoot().focus();
    }

    @Override
    public <R> Optional<? extends Node<T, R, ?>> rebuild(TypeToken<R> returnType) {
        return this.rebuild().castToReturnType(returnType);
    }

    @Override
    public <R> Node<T, R, ?> rebuildOrThrow(TypeToken<R> returnType) {
        return this.rebuild().castToReturnType(returnType).orElseThrow();
    }

    private NonTerminal<T, ?, ?> applyUpdatesAndGetParent(Path<T> path) {
        if (nodeAtFocusesPosition(path) == focus) {
            return path.parent();
        }

        return path.parent().withChildOrThrow(focus, path.index());
    }

    private static <T> Node<T, ?, ?> nodeAtFocusesPosition(Path<T> path) {
        return path.parent().children().getOrThrow(path.index());
    }

    private Optional<Zipper<T, ?>> sibling(int delta) {
        return switch (context) {
            case Root<T> _ -> Optional.empty();
            case Path<T> path -> {
                final NonTerminal<T, ?, ?> newParent = applyUpdatesAndGetParent(path);
                final int newIndex = path.index() + delta;
                yield newParent.children().get(newIndex)
                        .map(child -> new ImmutableZipper<>(
                                child,
                                new Path<>(newParent, newIndex, path.up())
                        ));
            }
        };
    }
}
