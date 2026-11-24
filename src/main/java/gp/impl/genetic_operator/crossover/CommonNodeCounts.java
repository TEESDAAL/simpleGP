package gp.impl.genetic_operator.crossover;

import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.Terminal;
import gp.impl.individual.tree.tree_utils.Context;

@SuppressWarnings("unchecked")
public enum CommonNodeCounts {;
    private static final ValidNodeCounter<?> ALL_VALID =
            new ValidNodeCounter<>() {
        @Override
        public int numValidNodes(
                Context<Object> context,
                Node<Object, ?, ?> node
        ) {
            return node.size();
        }

        @Override
        public boolean isValidNode(
                Context<Object> context,
                Node<Object, ?, ?> node
        ) {
            return true;
        }
    };

    private static final ValidNodeCounter<?> ONLY_NON_TERMINALS =
            new ValidNodeCounter<>() {
        @Override
        public int numValidNodes(
                Context<Object> context,
                Node<Object, ?, ?> node
        ) {
            return node.size() - node.numTerminals();
        }

        @Override
        public boolean isValidNode(
                Context<Object> context,
                Node<Object, ?, ?> node
        ) {
            return switch (node) {
                case Terminal<?, ?> _ -> false;
                case NonTerminal<?, ?, ?> _ -> true;
            };
        }
    };

    private static final ValidNodeCounter<?> ONLY_TERMINALS = new ValidNodeCounter<>() {
        @Override
        public int numValidNodes(
                Context<Object> context,
                Node<Object, ?, ?> node
        ) {
            return node.numTerminals();
        }

        @Override
        public boolean isValidNode(
                Context<Object> context,
                Node<Object, ?, ?> node
        ) {
            return switch (node) {
                case Terminal<?, ?> _ -> true;
                case NonTerminal<?, ?, ?> _ -> false;
            };
        }
    };

    private static final ValidNodeCounter<?> EXCLUDE_ROOT = new ValidNodeCounter<>() {
        @Override
        public int numValidNodes(
                Context<Object> context,
                Node<Object, ?, ?> node
        ) {
            if (context.depthInTree() == 0) {
                return node.size() - 1;
            }
            return node.size();
        }

        @Override
        public boolean isValidNode(
                Context<Object> context,
                Node<Object, ?, ?> node
        ) {
            return context.depthInTree() != 0;
        }
    };

    public static <T> ValidNodeCounter<T> allValid() {
        return (ValidNodeCounter<T>) ALL_VALID;
    }

    public static <T> ValidNodeCounter<T> onlyTerminals() {
        return (ValidNodeCounter<T>) ONLY_TERMINALS;
    }

    public static <T> ValidNodeCounter<T> onlyNonTerminals() {
        return (ValidNodeCounter<T>) ONLY_NON_TERMINALS;
    }

    public static <T> ValidNodeCounter<T> excludeRoot() {
        return (ValidNodeCounter<T>) EXCLUDE_ROOT;
    }
}
