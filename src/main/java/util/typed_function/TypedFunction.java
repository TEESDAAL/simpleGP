package util.typed_function;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NodeCreator;
import gp.impl.individual.tree.non_terminals.UnaryNode;
import util.Preconditions;
import util.sequence.impls.Solo;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public interface TypedFunction<A, R> extends
        util.typed_function.NodeFunction<R, TypedFunction<A, R>>,
        Function<A, R>
{
    static <A, R> TypedFunction<A, R> of(
            Function<A, R> f,
            TypeToken<A> inputType,
            TypeToken<R> returnType
    ) {
        return new TypedFunctionImpl<>(
                f,
                inputType,
                returnType
        );
    }

    @Override
    default int arity() {
        return 1;
    }

    TypeToken<A> inputType();

    @Override
    default <Terminals> Optional<Node<Terminals, R, ?>> toNode(
            String name, NodeCreator<Terminals> childSupplier
    ) {
        return childSupplier.createNode(inputType()).map(
                n -> UnaryNode.of(
                        name,
                        this,
                        n
                )
        );
    }

    @Override
    default Solo<TypeToken<?>> inputTypes() {
        return Solo.of(inputType());
    }

    TypeToken<R> returnType();
}

record TypedFunctionImpl<A, R>(
        Function<A, R> function,
        TypeToken<A> inputType,
        TypeToken<R> returnType
) implements TypedFunction<A, R> {
    TypedFunctionImpl {
        Preconditions.ensureAllNonNull(Map.of(
                "function", function,
                "inputType", inputType,
                "returnType", returnType
        ));
    }

    @Override
    public R apply(A a) {
        return function.apply(a);
    }

    @Override
    public TypedFunction<A, R> cached() {
        final Map<A, R> cache = new ConcurrentHashMap<>();
        return new TypedFunctionImpl<>(
                a -> cache.computeIfAbsent(a, this),
                inputType,
                returnType
        );
    }
}
