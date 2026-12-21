package gp.impl.individual.tree;

import com.google.common.reflect.TypeToken;
import gp.core.primitive_set.PrimitiveSet;
import gp.impl.individual.tree.non_terminals.BinaryNode;
import gp.impl.individual.tree.non_terminals.QuaternaryNode;
import gp.impl.individual.tree.non_terminals.TrinaryNode;
import gp.impl.individual.tree.non_terminals.UnaryNode;
import gp.impl.individual.tree.tree_utils.TreeVisitor;
import gp.impl.individual.tree.tree_utils.TreeVisitorUnknownReturnType;
import util.Mutable;
import util.Updater;
import util.typed_function.TypedBiFunction;
import util.typed_function.TypedFunction;
import util.typed_function.TypedQuadFunction;
import util.typed_function.TypedTriFunction;

import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public sealed interface Node<
        T, R,
        Self extends Node<T, R, Self>
> permits Terminal, NonTerminal {
    Mutable<Integer> CACHE_HITS = Mutable.of(0);

    static <T, R> Node<T, R, ?> fromLispString(
            String lispTree,
            PrimitiveSet<T> primitiveSet,
            EphemeralRandomConstantParser<T> ephemeralRandomConstantParser,
            TypeToken<R> returnType
    ) {
        return IntermediateParsingForm.from(lispTree)
                .createNode(
                        primitiveSet,
                        ephemeralRandomConstantParser,
                        returnType
                );
    }

    static <T, R> Stream<Node<T, R, ?>> everyLispStringReconstruction(
            String lispTree,
            PrimitiveSet<T> primitiveSet,
            TypeToken<R> returnType
    ) {
        return IntermediateParsingForm.from(lispTree)
                .createAllReconstructions(primitiveSet, returnType);
    }

    static <T, R> Terminal<T, R> term(
            String name,
            Function<T, R> extractor,
            TypeToken<R> returnType
    ) {
        return Terminal.of(
                name,
                extractor,
                returnType
        );
    }

    static <T, A, R> UnaryNode<T, A, R> unary(
            String name,
            TypedFunction<A, R> transformer,
            Node<T, A, ?> inputNode
    ) {
        return UnaryNode.of(
                name,
                transformer,
                inputNode
        );
    }

    static <T, A, B, R> BinaryNode<T, A, B, R> bin(
            String name,
            TypedBiFunction<A, B, R> combiner,
            Node<T, A, ?> leftChild,
            Node<T, B, ?> rightChild
    ) {
        return BinaryNode.of(
                name,
                combiner,
                leftChild,
                rightChild
        );
    }

    static <T, A, B, C, R> TrinaryNode<T, A, B, C, R> tri(
            String name,
            TypedTriFunction<A, B, C, R> combiner,
            Node<T, A, ?> leftChild,
            Node<T, B, ?> middleChild,
            Node<T, C, ?> rightChild
    ) {
        return TrinaryNode.of(
                name,
                combiner,
                leftChild,
                middleChild,
                rightChild
        );
    }

    static <T, A, B, C, D, R> QuaternaryNode<T, A, B, C, D, R> tri(
            String name,
            TypedQuadFunction<A, B, C, D, R> combiner,
            Node<T, A, ?> leftChild,
            Node<T, B, ?> middleLeftChild,
            Node<T, C, ?> middleRightChild,
            Node<T, D, ?> rightChild
    ) {
        return QuaternaryNode.of(
                name,
                combiner,
                leftChild,
                middleLeftChild,
                middleRightChild,
                rightChild
        );
    }

    Self self();

    R evaluate(T terminals);

    String name();
    Self withName(String newName);
    default Self replaceName(Updater<String> updater) {
        return this.withName(updater.apply(this.name()));
    }

    TypeToken<R> returnType();

    <U> U visit(TreeVisitor<T, R, U> visitor);
    <U> U visit(TreeVisitorUnknownReturnType<T, U> visitor);

    Stream<Node<T, ?, ?>> stream();

    int depth();

    int size();
    // "(+ (+ (* AT_TD S_FB) (+ (* AT_TD S_FB) (- (* AT_TD S_FB) AT_DCA))) (+ (- (+ A_Cap (- A_BB T_TR)) AT_DCA) AT_TD))",

    default String toLispExpression() {
        return this.visit(new TreeVisitor<>() {
            @Override
            public String terminal(Terminal<T, R> term) {
                return term.name();
            }

            @Override
            public String nonTerminal(NonTerminal<T, R, ?> nonTerm) {
                return "("
                       + nonTerm.name()
                       + " "
                       + nonTerm.children().stream()
                               .map(Node::toLispExpression)
                               .collect(Collectors.joining(" "))
                       + ")";
            }
        });
    }

    <NewR> Optional<? extends Node<T, NewR, ?>> castToReturnType(
            TypeToken<NewR> returnType
    );
    <NewR> Node<T, NewR, ?> castToReturnTypeOrThrow(TypeToken<NewR> returnType);

    int numTerminals();
}
