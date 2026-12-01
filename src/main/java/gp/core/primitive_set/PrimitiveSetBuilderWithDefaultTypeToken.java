package gp.core.primitive_set;

import com.google.common.reflect.TypeToken;
import gp.core.initializer.EphemeralConstant;
import gp.core.initializer.TypedTerminal;
import gp.impl.individual.tree.NamedNodeFunction;
import util.QuadFunction;
import util.TriFunction;

import java.util.function.BiFunction;
import java.util.function.Function;

public class PrimitiveSetBuilderWithDefaultTypeToken<T, R> implements PrimitiveSetBuilder<
        T,
        PrimitiveSetBuilderWithDefaultTypeToken<T, R>
> {

    private final PrimitiveSetBuilder<T, ?> innerBuilder;
    private final TypeToken<R> defaultType;

    PrimitiveSetBuilderWithDefaultTypeToken(
            PrimitiveSetBuilder<T, ?> innerBuilder,
            TypeToken<R> defaultType
    ) {
        this.innerBuilder = innerBuilder;
        this.defaultType = defaultType;
    }

    public PrimitiveSetBuilderWithDefaultTypeToken<T, R> addTerminal(
            String name,
            Function<T, R> terminalFunction
    ) {
        return this.addTerminal(TypedTerminal.of(
                name,
                terminalFunction,
                defaultType
        ));
    }
    public PrimitiveSetBuilderWithDefaultTypeToken<T, R> addUncachedTerminal(
            String name,
            Function<T, R> terminalFunction
    ) {
        return this.addTerminal(TypedTerminal.uncached(
                name,
                terminalFunction,
                defaultType
        ));
    }

    @Override
    public PrimitiveSetBuilderWithDefaultTypeToken<T, R> self() {
        return this;
    }

    @Override
    public PrimitiveSetBuilderWithDefaultTypeToken<T, R> addTerminal(
            TypedTerminal<T, ?> terminal
    ) {
        innerBuilder.addTerminal(terminal);
        return this;
    }

    public PrimitiveSetBuilderWithDefaultTypeToken<T, R> addUnaryFunction(
            String name,
            Function<R, R> nonTerminal
    ) {
        return this.addNonTerminal(
                name,
                nonTerminal,
                defaultType,
                defaultType
        );
    }

    public PrimitiveSetBuilderWithDefaultTypeToken<T, R> addBinaryFunction(
            String name,
            BiFunction<R, R, R> nonTerminal
    ) {
        return this.addNonTerminal(
                name,
                nonTerminal,
                defaultType,
                defaultType,
                defaultType
        );
    }

    public PrimitiveSetBuilderWithDefaultTypeToken<T, R> addTrinaryFunction(
            String name,
            TriFunction<R, R, R, R> nonTerminal
    ) {
        return this.addNonTerminal(
                name,
                nonTerminal,
                defaultType,
                defaultType,
                defaultType,
                defaultType
        );
    }

    public PrimitiveSetBuilderWithDefaultTypeToken<T, R> addQuadFunction(
            String name,
            QuadFunction<R, R, R, R, R> nonTerminal
    ) {
        return this.addNonTerminal(
                name,
                nonTerminal,
                defaultType,
                defaultType,
                defaultType,
                defaultType,
                defaultType
        );
    }

    @Override
    public PrimitiveSetBuilderWithDefaultTypeToken<T, R> addNonTerminal(
            NamedNodeFunction<?, ?> nonTerminal
    ) {
        innerBuilder.addNonTerminal(nonTerminal);
        return this;
    }

    @Override
    public <C> PrimitiveSetBuilderWithDefaultTypeToken<T, R> addEphemeralConstant(
            EphemeralConstant<C> ephemeralConstant
    ) {
        innerBuilder.addEphemeralConstant(ephemeralConstant);
        return this;
    }

    @Override
    public PrimitiveSet<T> build() {
        return innerBuilder.build();
    }
}
