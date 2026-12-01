package gp.impl.individual.tree.tree_utils;

import gp.impl.individual.tree.NonTerminal;
import gp.impl.individual.tree.Terminal;

public interface TreeVisitorUnknownReturnType<T, U> {
        U terminal(Terminal<T,?> terminal);
        U nonTerminal(NonTerminal<T,?,?> nonTerminal);
}
