package impl.individual.tree;

import gp.core.primitive_set.PrimitiveSet;
import gp.core.primitive_set.PrimitiveSetBuilder;
import gp.impl.genetic_operator.unit.MaxDepth;
import gp.impl.genetic_operator.unit.MaxTries;
import gp.impl.genetic_operator.unit.PopulationSize;
import gp.impl.individual.SingleTreeIndividual;
import gp.impl.individual.tree.EphemeralRandomConstantParser;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.Terminal;
import gp.impl.individual.tree.non_terminals.BinaryNode;
import gp.impl.individual.tree.non_terminals.UnaryNode;
import gp.impl.initializer.Initialisers;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import util.random.RandomSource;
import util.typed_function.TypedBiFunction;
import util.typed_function.TypedFunction;

import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.ANY;
import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.DOUBLE;
import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.STR;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

public class TestLispExpressions {
    private static final int REPETITIONS = 1000;

    public static final PrimitiveSet<Double> primitiveSet = PrimitiveSetBuilder.<Double>empty()
            .addUncachedTerminal("x", x -> x, DOUBLE)
            .addNonTerminal("square", x -> x * x, DOUBLE, DOUBLE)
            .addNonTerminal("max", Math::max, DOUBLE, DOUBLE, DOUBLE)
            .addNonTerminal("min", Math::min, DOUBLE, DOUBLE, DOUBLE)
            .addNonTerminal("neg", x -> -x, DOUBLE, DOUBLE)
            .addNonTerminal("toStr", Object::toString, ANY, STR)
            .build();

    static BinaryNode<Double, Double, Double, Double> min(
            Node<Double, Double, ?> left,
            Node<Double, Double, ?> right
    ) {
        return Node.bin(
                "min",
                TypedBiFunction.of(Math::min, DOUBLE, DOUBLE, DOUBLE),
                left, right
        );
    }
    static BinaryNode<Double, Double, Double, Double> max(
            Node<Double, Double, ?> left,
            Node<Double, Double, ?> right
    ) {
        return Node.bin(
                "min",
                TypedBiFunction.of(Math::max, DOUBLE, DOUBLE, DOUBLE),
                left, right
        );
    }

    static UnaryNode<Double, Double, Double> neg(
            Node<Double, Double, ?> input
    ) {
        return Node.unary(
                "neg",
                TypedFunction.of(x -> -x, DOUBLE, DOUBLE),
                input
        );
    }

    static UnaryNode<Double, Double, Double> square(
            Node<Double, Double, ?> input
    ) {
        return Node.unary(
                "square",
                TypedFunction.of(x -> x*x, DOUBLE, DOUBLE),
                input
        );
    }

    static Terminal<Double, Double> x() {
        return Terminal.of("x", _ -> 1.0, DOUBLE);
    }

    @Test
    public void testSmallExample() {
        final var node = max(min(x(), square(x())), neg(x()));
        assertEquals(
                node.toLispExpression(),
                Node.fromLispString(
                        node.toLispExpression(),
                        primitiveSet,
                        EphemeralRandomConstantParser.noEphemeralConstants(),
                        DOUBLE
                ).toLispExpression()
        );
    }

    @RepeatedTest(REPETITIONS)
    public void testLispStringWorks(RepetitionInfo info) {
        final int seed = info.getCurrentRepetition();
        final var initialiser = Initialisers.grow(
                RandomSource.of(seed),
                primitiveSet,
                PopulationSize.of(1000),
                MaxTries.of(1),
                MaxDepth.of(3),
                STR
        );

        System.out.println("Started Initialising");
        final var pop = initialiser.initialize()
                .map(SingleTreeIndividual::tree);
        System.out.println("Finished Initialising");
        pop.forEach(
                tree -> assertEquals(tree.toLispExpression(), Node.fromLispString(
                        tree.toLispExpression(),
                        primitiveSet,
                        EphemeralRandomConstantParser.noEphemeralConstants(),
                        STR
                ).toLispExpression())
        );
        final var reconstructedPop = pop.map(Node::toLispExpression)
                .<Node<Double, String, ?>>map(n -> Node.<Double, String>fromLispString(
                        n,
                        primitiveSet,
                        EphemeralRandomConstantParser.noEphemeralConstants(),
                        STR)
                );
        for (int i = 0; i < pop.size(); i++) {
            final var originalTree =  pop.get(i);
            final var reconstructedTree = reconstructedPop.get(i);
            assertEquals(
                    originalTree.toLispExpression(),
                    reconstructedTree.toLispExpression()
            );
            assertSame(
                    originalTree,
                    reconstructedTree
            );
        }
    }
}
