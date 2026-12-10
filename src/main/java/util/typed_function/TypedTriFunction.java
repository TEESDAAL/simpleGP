package util.typed_function;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.NodeCreator;
import gp.impl.individual.tree.non_terminals.TrinaryNode;
import util.OptionUtils;
import util.Preconditions;
import util.TriFunction;
import util.Triple;
import util.sequence.impls.Trio;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public interface TypedTriFunction<A, B, C, R>
        extends NodeFunction<R, TypedTriFunction<A, B, C, R>>,
        TriFunction<A, B, C, R>
{
    static <A, B, C, R> TypedTriFunction<A, B, C, R> of(
            TriFunction<A, B, C, R> triFunction,
            TypeToken<A> leftType,
            TypeToken<B> middleType,
            TypeToken<C> rightType,
            TypeToken<R> returnType
    ) {
        return new TypedTriFunctionImpl<>(
                triFunction,
                leftType,
                middleType,
                rightType,
                returnType
        );
    }

    @Override
    default int arity() {
        return 3;
    }

    TypeToken<A> leftType();

    TypeToken<B> middleType();

    TypeToken<C> rightType();

    TypeToken<R> returnType();

    @Override
    default <Terminals> Optional<TrinaryNode<Terminals, A, B, C, R>> toNode(
            String name,
            NodeCreator<Terminals> childSupplier
    ) {
        return OptionUtils.and(
                childSupplier.createNode(leftType()),
                () -> childSupplier.createNode(middleType()),
                () -> childSupplier.createNode(rightType()),
                (l, m, r) -> TrinaryNode.of(
                        name,
                        this,
                        l,
                        m,
                        r
                )
        );
    }

    @Override
    default Trio<TypeToken<?>> inputTypes() {
        return Trio.of(leftType(), middleType(), rightType());
    }

    @Override
    default TypedTriFunction<A, B, C, R> cached() {
        final Map<Triple<Object, A, B, C>, R> cache = new ConcurrentHashMap<>();
        return new TypedTriFunctionImpl<>(
                (a, b, c) -> cache.computeIfAbsent(
                        Triple.of(a, b, c),
                        p -> p.reduce(this)
                ),
                leftType(),
                middleType(),
                rightType(),
                returnType()
        );
    }

}

record TypedTriFunctionImpl<A, B, C, R>(
        TriFunction<A, B, C, R> triFunction,
        TypeToken<A> leftType,
        TypeToken<B> middleType,
        TypeToken<C> rightType,
        TypeToken<R> returnType
) implements TypedTriFunction<A, B, C, R> {
    TypedTriFunctionImpl {
        Preconditions.ensureAllNonNull(Map.of(
                "triFunction", triFunction,
                "leftType",  leftType,
                "middleType", middleType,
                "rightType", rightType,
                "returnType", returnType
        ));
    }

    @Override
    public R apply(A a, B b, C c) {
        return triFunction.apply(a, b, c);
    }
}
