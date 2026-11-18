package gp.impl.genetic_operator.crossover;

import gp.impl.individual.tree.Node;

public interface ValidNodeCounter<T> {
    int numValidNodes(int depthInParent, Node<T, ?, ?> node);
    boolean isValidNode(int depthInParent, Node<T, ?, ?> node);
}
