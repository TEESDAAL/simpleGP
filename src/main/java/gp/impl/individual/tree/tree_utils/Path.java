package gp.impl.individual.tree.tree_utils;

import gp.impl.individual.tree.NonTerminal;

import java.util.Objects;

public final class Path<T> implements Context<T> {
    private final NonTerminal<T, ?, ?> parent;
    private final int index;
    private final Context<T> up;
    private final int depth;
    public Path(
            NonTerminal<T, ?, ?> parent,
            int index,
            Context<T> up
    ) {
        this.parent = parent;
        this.index = index;
        this.up = up;
        depth = 1 + up.depthInTree();
    }

    @Override
    public int depthInTree() {
        return depth;
    }

    @Override
    public boolean isRoot() {
        return false;
    }

    public NonTerminal<T, ?, ?> parent() {
        return parent;
    }

    public int indexInParent() {
        return index;
    }

    public Context<T> up() {
        return up;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || obj.getClass() != this.getClass()) {
            return false;
        }
        final var that = (Path<?>) obj;
        return Objects.equals(this.parent, that.parent)
               && this.index == that.index
               && Objects.equals(this.up, that.up);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parent, index, up);
    }

    @Override
    public String toString() {
        return "Path["
               + "parent=" + parent + ", "
               + "index=" + index + ", "
               + "up=" + up + ']';
    }

}
