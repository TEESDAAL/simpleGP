package gp.impl.individual.tree.tree_utils;

import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.Terminal;
import util.sequence.Sequence;

import java.util.Optional;

/**
 * A collection of useful visitors for functions that seem useful for nodes,
 * but for whatever reason do not deserve the privilege of being made into a method.
 * <p>
 * Note: this area may serve as a staging ground for testing of new methods.
 */
public enum CommonVisitors {;
    private static final TreeVisitorUnknownReturnType<
            ?,
            Optional<Sequence<? extends Node<?, ?, ?>>>
    > CHILDREN = new TreeVisitorUnknownReturnType<>() {

        @Override
        public Optional<Sequence<? extends Node<?, ?, ?>>> terminal(
                Terminal<Object, ?> terminal
        ) {
            return Optional.empty();
        }

        @Override
        public Optional<Sequence<? extends Node<?, ?, ?>>> nonTerminal(
                NonTerminal<Object, ?, ?> nonTerminal
        ) {
            return Optional.of(nonTerminal.children());
        }
    };

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <T> TreeVisitorUnknownReturnType<
            T,
            Optional<Sequence<? extends Node<T, ?, ?>>>
    > children() {
        return (TreeVisitorUnknownReturnType<
                T,
                Optional<Sequence<? extends Node<T, ?, ?>>>
        >) (TreeVisitorUnknownReturnType) CHILDREN;
    }

}
