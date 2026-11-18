package gp.impl.individual.tree.tree_utils;

import gp.impl.individual.tree.NonTerminal;

public record Path<T>(
        NonTerminal<T, ?, ?> parent,
        int index,
        Context<T> up
) implements Context<T> {
    @Override
    public int depthInTree() {
        return 1 + up.depthInTree();
    }
}
