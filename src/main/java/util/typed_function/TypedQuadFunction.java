package util.typed_function;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.NodeCreator;
import gp.impl.individual.tree.non_terminals.QuaternaryNode;
import util.OptionUtils;
import util.Preconditions;
import util.QuadFunction;
import util.Quadruple;
import util.sequence.impls.Quartet;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public interface TypedQuadFunction<A, B, C, D, R>
        extends NodeFunction<R, TypedQuadFunction<A, B, C, D, R>>,
        QuadFunction<A, B, C, D, R>
{
    static <A, B, C, D, R> TypedQuadFunction<A, B, C, D, R> of(
            QuadFunction<A, B, C, D, R> f,
            TypeToken<A> leftType,
            TypeToken<B> middleLeftType,
            TypeToken<C> middleRightType,
            TypeToken<D> rightType,
            TypeToken<R> returnType
    ) {
        return new TypedQuadFunctionImpl<>(
                f,
                leftType,
                middleLeftType,
                middleRightType,
                rightType,
                returnType
        );
    }

    @Override
    default int arity() {
        return 4;
    }

    TypeToken<A> leftType();

    TypeToken<B> middleLeftType();

    TypeToken<C> middleRightType();

    TypeToken<D> rightType();

    @Override
    default <T> Optional<QuaternaryNode<T, A, B, C, D, R>> toNode(
            String name, NodeCreator<T> childSupplier
    ) {
        return OptionUtils.and(
                childSupplier.createNode(leftType()),
                () -> childSupplier.createNode(middleLeftType()),
                () -> childSupplier.createNode(middleRightType()),
                () -> childSupplier.createNode(rightType()),
                (left, middleLeft, middleRight, right) -> QuaternaryNode.of(
                        name,
                        this,
                        left,
                        middleLeft,
                        middleRight,
                        right
                )
        );
    }

    @Override
    default Quartet<TypeToken<?>> inputTypes() {
        return Quartet.of(leftType(), middleLeftType(), middleRightType(), rightType());
    }

    @Override
    default TypedQuadFunction<A, B, C, D, R> cached() {
        final Map<Quadruple<Object, A, B, C, D>, R> cache = new ConcurrentHashMap<>();
        return new TypedQuadFunctionImpl<>(
                // I don't know why I have to cast to an R?
                (a, b, c, d) -> (R) cache.<R>computeIfAbsent(
                        Quadruple.of(a, b, c, d),
                        p -> (R) this.apply(p.first(), p.second(), p.third(), p.fourth())
                ),
                leftType(),
                middleLeftType(),
                middleRightType(),
                rightType(),
                returnType()
        );
    }

    TypeToken<R> returnType();
}

record TypedQuadFunctionImpl<A, B, C, D, R>(
        QuadFunction<A, B, C, D, R> quadFunction,
        TypeToken<A> leftType,
        TypeToken<B> middleLeftType,
        TypeToken<C> middleRightType,
        TypeToken<D> rightType,
        TypeToken<R> returnType
) implements TypedQuadFunction<A, B, C, D, R> {
    TypedQuadFunctionImpl {
        Preconditions.ensureAllNonNull(Map.of(
                "quadFunction", quadFunction,
                "leftType", leftType,
                "middleLeftType", middleLeftType,
                "middleRightType", middleRightType,
                "rightType", rightType,
                "returnType", returnType
        ));
    }

    @Override
    public R apply(A a, B b, C c, D d) {
        return quadFunction.apply(a, b, c, d);
    }
}
