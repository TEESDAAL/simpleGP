package gp.impl.genetic_operator.crossover;

import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.tree_utils.Context;

public interface ValidNodeCounter<T> {
    int numValidNodes(Context<T> context, Node<T, ?, ?> node);
    boolean isValidNode(Context<T> context, Node<T, ?, ?> node);
}
