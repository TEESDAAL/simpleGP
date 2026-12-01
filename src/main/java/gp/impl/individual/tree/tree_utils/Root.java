package gp.impl.individual.tree.tree_utils;

public final class Root<T> implements Context<T> {
    static final Root<?> INSTANCE = new Root<>();

    private Root() {}

    @Override
    public int depthInTree() {
        return 0;
    }

    @Override
    public boolean isRoot() {
        return true;
    }
}
