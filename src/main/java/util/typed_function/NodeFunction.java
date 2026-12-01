package util.typed_function;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.Node;
import gp.impl.individual.tree.NodeCreator;
import util.sequence.Sequence;

import java.util.Optional;

public interface NodeFunction<R, Self extends NodeFunction<R, Self>> {
    <T> Optional<? extends Node<T, R, ?>> toNode(
            String name,
            NodeCreator<T> childSupplier
    );

    TypeToken<R> returnType();

    Sequence<TypeToken<?>> inputTypes();

    int arity();

    Self cached();
}
