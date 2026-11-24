package gp.impl.individual.multitree;

import gp.Population;
import gp.core.individual.Individual;
import gp.core.initializer.Initialiser;
import gp.impl.individual.lineage.Lineage;
import gp.impl.individual.lineage.Untracked;
import util.Preconditions;
import util.QuadFunction;

import java.util.stream.IntStream;

public enum MultiTreeUtils {;

    public static <
            I1 extends Individual<?, ?>,
            I2 extends Individual<?, ?>,
            I3 extends Individual<?, ?>,
            M extends MultiTreeIndividual<?, ?>
            > Initialiser<M> initialiseWith(
            Initialiser<I1> firstInitializer,
            Initialiser<I2> secondInitializer,
            Initialiser<I3> thirdInitializer,
            QuadFunction<I1, I2, I3, Lineage, M> constructor
    ) {

        return new Initialiser<>() {
            @Override
            public Population<M> initialize() {
                final Population<I1> firstPop = firstInitializer.initialize();
                final Population<I2> secondPop = secondInitializer.initialize();
                final Population<I3> thirdPop = thirdInitializer.initialize();
                Preconditions.ensureTrue(
                        firstPop.size() == secondPop.size()
                        && secondPop.size() == thirdPop.size(),
                        "Populations produced by the initialisers "
                        + "must have the same size"
                );

                return IntStream.range(0, firstPop.size())
                        .mapToObj(i -> constructor.apply(
                                firstPop.get(i),
                                secondPop.get(i),
                                thirdPop.get(i),
                                Lineage.progenitor(this)
                        )).collect(Population.toPopulation());
            }
        };
    }

    public static <
            I1 extends Individual<?, ?>,
            I2 extends Individual<?, ?>,
            I3 extends Individual<?, ?>,
            M extends MultiTreeIndividual<?, ?>
            > Initialiser<M> initialiseUntracked(
            Initialiser<I1> firstInitializer,
            Initialiser<I2> secondInitializer,
            Initialiser<I3> thirdInitializer,
            QuadFunction<I1, I2, I3, Untracked, M> constructor
    ) {

        return () -> {
            final Population<I1> firstPop = firstInitializer.initialize();
            final Population<I2> secondPop = secondInitializer.initialize();
            final Population<I3> thirdPop = thirdInitializer.initialize();
            Preconditions.ensureTrue(
                    firstPop.size() == secondPop.size()
                    && secondPop.size() == thirdPop.size(),
                    "Populations produced by the initialisers "
                    + "must have the same size"
            );

            return IntStream.range(0, firstPop.size())
                    .mapToObj(i -> constructor.apply(
                            firstPop.get(i),
                            secondPop.get(i),
                            thirdPop.get(i),
                            Lineage.UNTRACKED
                    )).collect(Population.toPopulation());
        };
    }
}
