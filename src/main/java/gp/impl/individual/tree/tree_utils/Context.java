package gp.impl.individual.tree.tree_utils;

import gp.impl.individual.tree.NonTerminal;

public sealed interface Context<T> permits Root, Path {
    int depthInTree();
    boolean isRoot();
    @SuppressWarnings("unchecked")
    static <T> Root<T> root() {
        return (Root<T>) Root.INSTANCE;
    }

    static <T> Path<T> path(NonTerminal<T, ?, ?> parent, int index, Context<T> up) {
        return new Path<>(parent, index, up);
    }
}
