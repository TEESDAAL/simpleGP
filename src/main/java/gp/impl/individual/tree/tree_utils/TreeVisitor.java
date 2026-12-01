package gp.impl.individual.tree.tree_utils;

import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.Terminal;

public interface TreeVisitor<T, R, U> {
    U terminal(Terminal<T, R> term);
    U nonTerminal(NonTerminal<T, R,?> nonTerm);
}

