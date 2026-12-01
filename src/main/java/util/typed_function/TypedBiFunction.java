package util.typed_function;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.NodeCreator;
import gp.impl.individual.tree.non_terminals.BinaryNode;
import util.OptionUtils;
import util.Preconditions;
import util.sequence.impls.Duo;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

public interface TypedBiFunction<A, B, R> extends NodeFunction<
        R, TypedBiFunction<A, B, R>
>, BiFunction<A, B, R> {
    static <A, B, R> TypedBiFunction<A, B, R> of(
            BiFunction<A, B, R> f,
            TypeToken<A> leftType,
            TypeToken<B> rightType,
            TypeToken<R> returnType
    ) {
        return new TypedBiFunctionImpl<>(f, leftType, rightType, returnType);
    }

    @Override
    default int arity() {
        return 2;
    }

    TypeToken<A> leftType();

    TypeToken<B> rightType();

    TypeToken<R> returnType();

    @Override
    default <Terminals> Optional<BinaryNode<Terminals, A, B, R>> toNode(
            String name, NodeCreator<Terminals> childSupplier
    ) {
        return OptionUtils.and(
                childSupplier.createNode(leftType()),
                () -> childSupplier.createNode(rightType()),
                (l, r) -> BinaryNode.of(
                        name,
                        this,
                        l,
                        r
                )
        );
    }

    @Override
    default Duo<TypeToken<?>> inputTypes() {
        return Duo.of(leftType(), rightType());
    }

    record Pair<A, B>(A a, B b) {
        <T> T reduce(BiFunction<A, B, T> combiner) {
            return combiner.apply(a, b);
        }
    }

    @Override
    default TypedBiFunction<A, B, R> cached() {
        final Map<Pair<A, B>, R> cache = new ConcurrentHashMap<>();
        return new TypedBiFunctionImpl<>(
                (a, b) -> cache.computeIfAbsent(new Pair<>(a, b),
                p -> p.reduce(this)),
                leftType(),
                rightType(),
                returnType()
        );
    }
}

record TypedBiFunctionImpl<A, B, R>(
        BiFunction<A, B, R> triFunction,
        TypeToken<A> leftType,
        TypeToken<B> rightType,
        TypeToken<R> returnType
) implements TypedBiFunction<A, B, R> {
    TypedBiFunctionImpl {
        Preconditions.ensureAllNonNull(Map.of(
                "triFunction", triFunction,
                "leftType", leftType,
                "rightType", rightType,
                "returnType", returnType
        ));
    }

    @Override
    public R apply(A a, B b) {
        return triFunction.apply(a, b);
    }
}
