package impl.individual.tree;

import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.Terminal;
import gp.impl.individual.tree.tree_utils.Zipper;
import org.junit.jupiter.api.Test;
import util.typed_function.TypedBiFunction;
import util.typed_function.TypedTriFunction;

import static gp.impl.individual.tree.tree_utils.CommonTypeTokens.DOUBLE;
import static org.junit.jupiter.api.Assertions.assertEquals;

record DataPoint(double x, double y) {}

public class ZipperTest {
    private static final Terminal<DataPoint, Double> x = Node.term(
            "x",
            DataPoint::x,
            DOUBLE
    );
    private static final Terminal<DataPoint, Double> y = Node.term(
            "y",
            DataPoint::y,
            DOUBLE
    );

    // (x * (x+x+y))
    static final Node<DataPoint, Double, ?> exampleTree = Node.bin(
            "mul",
            TypedBiFunction.of(
                    (a, b) -> a * b,
                    DOUBLE,
                    DOUBLE,
                    DOUBLE
            ),
            x,
            Node.tri(
                    "sum",
                    TypedTriFunction.of(
                            (a, b, c) -> a + b + c,
                            DOUBLE, DOUBLE, DOUBLE,
                            DOUBLE
                    ),
                    x, x, y
            )
    );

    @Test
    void testZipper() {
        // (x * (x+x+y))
        assertEquals(
                4.0,
                exampleTree.evaluate(new DataPoint(1.0, 2.0))
        );
        // (x - (x+x+y))
        final var newTree = Zipper.of(exampleTree)
                .modifyOrThrow(n -> n.withName("-"))
                .intoBinaryNodeOrThrow()
                .modifyOrThrow(
                        n -> n.cast(
                                DOUBLE,
                                DOUBLE,
                                DOUBLE
                        ).withCombiner((a, b) -> a-b)
                )
                .rebuildOrThrow(exampleTree.returnType());

        assertEquals(-3, newTree.evaluate(new DataPoint(1.0, 2.0)));
    }

}
