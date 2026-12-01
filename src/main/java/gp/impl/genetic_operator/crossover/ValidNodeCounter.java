package gp.impl.genetic_operator.crossover;

import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.tree_utils.Context;

import static gp.impl.genetic_operator.crossover.Crossover.boolToInt;

public interface ValidNodeCounter<T> {
    int numValidNodes(Context<T> context, Node<T, ?, ?> node);
    boolean isValidNode(Context<T> context, Node<T, ?, ?> node);

    default ValidNodeCounter<T> excludeRoot() {
        final var self = this;
        return new ValidNodeCounter<T>() {
            @Override
            public int numValidNodes(
                    Context<T> context,
                    Node<T, ?, ?> node
            ) {
                final boolean rootNowExcluded = context.isRoot()
                                                && self.isValidNode(context, node);
                return self.numValidNodes(context, node)
                       - boolToInt(rootNowExcluded);
            }

            @Override
            public boolean isValidNode(
                    Context<T> context,
                    Node<T, ?, ?> node
            ) {
                return !context.isRoot()
                       && self.isValidNode(context, node);
            }
        };
    }
}
