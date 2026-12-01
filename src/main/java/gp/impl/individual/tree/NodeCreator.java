package gp.impl.individual.tree;

import com.google.common.reflect.TypeToken;

import java.util.Optional;

public interface NodeCreator<Terminals> {
    <R> Optional<Node<Terminals, R, ?>> createNode(TypeToken<R> returnType);
}
