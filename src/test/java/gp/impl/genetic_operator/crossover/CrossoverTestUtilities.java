package gp.impl.genetic_operator.crossover;

import gp.core.primitive_set.PrimitiveSetBuilder;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.genetic_operator.unit.PopulationSize;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.Terminal;
import gp.impl.initializer.Initialisers;
import util.random.RandomSource;
import util.typed_function.TypedBiFunction;

import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.INT;


public enum CrossoverTestUtilities {;
    static final Terminal<Void, Integer> a = intLeaf("a", 1);
    static final Terminal<Void, Integer> b = intLeaf("b", 2);
    static final Terminal<Void, Integer> c = intLeaf("c", 3);
    static final Terminal<Void, Integer> d = intLeaf("d", 4);
    static final Terminal<Void, Integer> e = intLeaf("e", 5);
    static final Terminal<Void, Integer> f = intLeaf("f", 6);

    static final Node<Void, Integer, ?> tiny1 = intAdd(intAdd(a, b), c);
    static final Node<Void, Integer, ?> tiny2 = intAdd(d, intAdd(e, f));

    static final Node<Void, Integer, ?> small1 = intAdd(intSub(tiny1, tiny2), tiny1);
    static final Node<Void, Integer, ?> small2 = intAdd(tiny2, intSub(tiny1, tiny1));

    static final Node<Void, Integer, ?> medium1 = intAdd(intSub(small1, small2), small1);
    static final Node<Void, Integer, ?> medium2 = intAdd(small2, intSub(small2, small1));

    static final Node<Void, Integer, ?> large1 = intSub(a, intAdd(intSub(medium1, medium1), medium2));
    static final Node<Void, Integer, ?> large2 = intAdd(intSub(medium2, intSub(medium1, medium2)), f);

    static Node<Void, Integer, ?> grow(RandomSource random, int maxDepth) {
        return Initialisers.grow(
                random,
                PrimitiveSetBuilder.<Void, Integer>withDefaultType(INT)
                        .addTerminal("a",  _ -> 1)
                        .addTerminal("b", _ -> 2)
                        .addTerminal("c",  _ -> 3)
                        .addTerminal("d", _ -> 4)
                        .addTerminal("e",  _ -> 5)
                        .addTerminal("f", _ -> 6)
                        .addBinaryFunction("+", Integer::sum)
                        .addBinaryFunction("-", (a, b) -> a - b)
                        .build(),
                PopulationSize.of(1),
                MaxTries.of(10),
                MaxDepth.of(maxDepth),
                INT
        ).createIndividual().tree();
    }

    static Terminal<Void, Integer> intLeaf(String name, int i) {
        return Node.term(name, c -> i, INT);
    }

    static Node<Void, Integer, ?> intAdd(Node<Void, Integer, ?> l, Node<Void, Integer, ?> r) {
        return Node.bin("+", TypedBiFunction.of(Integer::sum, INT, INT, INT), l, r);
    }

    static Node<Void, Integer, ?> intSub(Node<Void, Integer, ?> l, Node<Void, Integer, ?> r) {
        return Node.bin("-", TypedBiFunction.of((a, b) -> a - b, INT, INT, INT), l, r);
    }
}
