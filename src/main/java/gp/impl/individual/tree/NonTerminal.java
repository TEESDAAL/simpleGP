package gp.impl.individual.tree;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.tree_utils.TreeVisitor;
import util.Updater;
import util.sequence.Sequence;

import java.util.Optional;
import java.util.stream.Stream;

public non-sealed interface NonTerminal<
        T, R,
        Self extends NonTerminal<T, R, Self>
> extends Node<T, R, Self> {

    /**
     * @return All the children of this non-terminal.
     */
    Sequence<? extends Node<T, ?, ?>> children();

    Optional<Self> withChild(
            Node<T, ?, ?> child,
            int index
    );

    Self withChildOrThrow(
            Node<T, ?, ?> child,
            int index
    );

    default Optional<? extends Node<T, ?, ?>> getChild(int index) {
        return this.children().get(index);
    }

    default Node<T, ?, ?> getChildOrThrow(int index) {
        return this.children().getOrThrow(index);
    }


    default Optional<Self> replaceChild(
            Updater<Node<T, ?, ?>> updater,
            int index
    ) {
        return this.withChild(
                updater.apply(children().getOrThrow(index)),
                index
        );
    }

    default Self replaceChildOrThrow(
            Updater<Node<T, ?, ?>> updater,
            int index
    ) {
        return this.withChildOrThrow(
                updater.apply(children().getOrThrow(index)),
                index
        );
    }

    @Override
    default Stream<Node<T, ?, ?>> stream() {
        return Stream.concat(
                Stream.of(this),
                children().stream().flatMap(Node::stream)
        );
    }
    /**
     * @return The input types for this node.
     */
    Sequence<TypeToken<?>> inputTypes();

    /**
     * Evaluate this individual for a set of given inputs
     * @param list The list of inputs, must be type compatible with
     * {@link this#inputTypes()}.
     * @return The result of evaluating this node on the given inputs.
     */
    R fromList(Sequence<?> list);

    @Override
    default <U> U visit(TreeVisitor<T, R, U> visitor) {
        return visitor.nonTerminal(this);
    }

    @Override
    default int numTerminals() {
        int terminalCount = 0;
        for (final Node<T, ?, ?> child : this.children()) {
            terminalCount += child.numTerminals();
        }
        return terminalCount;
    }
}
