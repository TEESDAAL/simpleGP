package gp.impl.individual.tree;

import com.google.common.reflect.TypeToken;
import gp.core.initializer.TypedTerminal;
import gp.core.primitive_set.PrimitiveSet;
import util.Preconditions;
import util.stream_util.Product;
import util.stream_util.StreamZipper;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;


public record IntermediateParsingForm(
        String operatorName,
        List<IntermediateParsingForm> arguments
) {
    static IntermediateParsingForm from(
            String lispExpression
    ) {
        final List<Token> tokens = Tokenizer.tokenize(lispExpression);
        Preconditions.ensureFalse(
                tokens.isEmpty(),
                lispExpression+" must give at least one token"
        );

        return Parser.parse(tokens);
    }

    <T, R> Node<T, R, ?> createNode(
            PrimitiveSet<T> primitiveSet,
            EphemeralRandomConstantParser<T> ephemeralRandomConstantParser,
            TypeToken<R> rootReturnType
    ) {
        allTerminalNames().forEach(name -> Preconditions.ensureTrue(
                primitiveSet.terminals().stream().map(TypedTerminal::name)
                        .anyMatch(name::equals)
                || ephemeralRandomConstantParser.parse(name).findAny().isEmpty(),
                () -> name
                      + " is a terminal in this tree but"
                      + " is not in the terminal set "
                      + primitiveSet.terminals()
        ));

        allNonTerminalNames().forEach(name -> Preconditions.ensureTrue(
                primitiveSet.nonTerminals().stream().map(NamedNodeFunction::name)
                        .collect(Collectors.toSet()).contains(name),
                () -> name
                      + " is a non-terminal in this tree but"
                      + " is not in the non-terminal set "
                      + primitiveSet.terminals()
        ));

        return onlyOne(createAllReconstructions(primitiveSet, rootReturnType));
    }
    private Stream<IntermediateParsingForm> stream() {
        return Stream.concat(
                Stream.of(this),
                this.arguments.stream().flatMap(IntermediateParsingForm::stream)
        );
    }
    private Stream<String> allTerminalNames() {
        return this.stream()
                .filter(node -> node.arguments.isEmpty())
                .map(IntermediateParsingForm::operatorName);
    }
    private Stream<String> allNonTerminalNames() {
        return this.stream()
                .filter(node -> !node.arguments.isEmpty())
                .map(IntermediateParsingForm::operatorName);
    }

    <T, R> Stream<Node<T, R, ?>> createAllReconstructions(
            PrimitiveSet<T> primitiveSet,
            TypeToken<R> rootReturnType
    ) {

        return switch (arguments.isEmpty()) {
            case true -> createAllTerminals(primitiveSet, rootReturnType);
            case false -> createAllNonTerminals(primitiveSet, rootReturnType);
        };
    }

    private <T, R> Stream<Node<T, R, ?>> createAllTerminals(
            PrimitiveSet<T> primitiveSet,
            TypeToken<R> rootReturnType
    ) {
        return Arrays.stream(primitiveSet.terminalsOfType(rootReturnType))
                .filter(terminal -> terminal.name().equals(operatorName))
                .map(TypedTerminal::toTerminal);
    }

    private <T, R> Stream<Node<T, R, ?>> createAllNonTerminals(
            PrimitiveSet<T> primitiveSet,
            TypeToken<R> rootReturnType
    ) {
        final int arity = arguments.size();
        assert arity != 0;

        return Arrays.stream(primitiveSet.validNonTerminals(rootReturnType))
                .filter(f -> f.function().arity() == arity)
                .filter(f -> f.name().equals(operatorName))
                .flatMap(f -> createAllNonTerminalsMatchingFunction(primitiveSet, f));
    }

    private <T, R> Stream<Node<T, R, ?>> createAllNonTerminalsMatchingFunction(
            PrimitiveSet<T> primitiveSet,
            NamedNodeFunction<R, ?> f
    ) {
        // TODO: we can optimise this by not collecting to a list
        final List<List<Node<T, ?, ?>>> allPossibleChildNodes = StreamZipper.zipOrThrow(
                f.function().inputTypes().stream(),
                this.arguments.stream(),
                (type, child) -> child.createAllReconstructions(
                        primitiveSet,
                        type
                ).<Node<T, ?, ?>>map(n -> n).toList()
        ).toList();

        // at least one of my children is impossible to construct
        if (allPossibleChildNodes.stream().anyMatch(List::isEmpty)) {
            return Stream.of();
        }

        return Product.of(
                allPossibleChildNodes,
                validChildCombination -> f.function().toNode(
                        operatorName,
                        new SupplyAndCastChildrenInOrder<>(validChildCombination)
                ).orElseThrow()
        );
    }

    // JOE: what do you think of this name
    private static final class SupplyAndCastChildrenInOrder<T> implements NodeCreator<T> {
        final Iterator<Node<T, ?, ?>> children;

        private SupplyAndCastChildrenInOrder(List<Node<T, ?, ?>> children) {
            this.children = children.iterator();
        }

        @Override
        public <R> Optional<Node<T, R, ?>> createNode(TypeToken<R> returnType) {
            return Optional.of(
                    children.next()
                            .<R>castToReturnTypeOrThrow(returnType)
            );
        }
    }

    public static <T> T onlyOne(Stream<T> stream) {
        return stream.reduce((_, _) -> {
            throw new IllegalArgumentException(
                    "Stream contained more than one element"
            );
        }).orElseThrow(
                () -> new IllegalArgumentException(
                        "Stream contained no elements."
                )
        );
    }
}
