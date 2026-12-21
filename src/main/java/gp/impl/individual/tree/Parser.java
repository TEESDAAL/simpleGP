package gp.impl.individual.tree;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

record RightParen() implements Token {
    public static final RightParen INSTANCE = new RightParen();
}
record LeftParen() implements Token {
    public static final LeftParen INSTANCE = new LeftParen();
}
record Atom(String text) implements Token {}

public enum Parser {;

    static IntermediateParsingForm parse(
            List<Token> tokens
    ) {
        final var tokenQueue = new ArrayDeque<>(tokens);
        final var result = parseExpression(tokenQueue);

        if (!tokenQueue.isEmpty()) {
            throw new IllegalArgumentException(
                    "Unexpected trailing tokens"
                    + tokenQueue
            );
        }

        return result;
    }

    private static IntermediateParsingForm parseExpression(Deque<Token> tokens) {
        return switch (tokens.poll()) {
            case Atom atom -> new IntermediateParsingForm(
                    atom.text(),
                    List.of()
            );
            case LeftParen _ -> parseOperation(tokens);
            case RightParen _ -> throw new IllegalArgumentException("Unexpected ')'");
        };
    }

    private static IntermediateParsingForm parseOperation(Deque<Token> tokens) {
        final var operator = switch (tokens.poll()) {
            case LeftParen _, RightParen _ ->
                    throw new IllegalArgumentException(
                            "Got parenthesis expecting expression"
                    );
            case Atom atom -> atom.text();
        };

        final var operands = new ArrayList<IntermediateParsingForm>();
        while (!tokens.isEmpty()) {
            switch (Objects.requireNonNull(tokens.poll())) {
                case LeftParen leftParen -> {
                    tokens.push(leftParen);
                    operands.add(parseExpression(tokens));
                }
                case RightParen _ -> {
                    return new IntermediateParsingForm(operator, operands);
                }
                case Atom atom -> operands.add(
                        new IntermediateParsingForm(atom.text(), List.of())
                );
            }
        }
        throw new IllegalArgumentException("Missing closing ')'");
    }
}
