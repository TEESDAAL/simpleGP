package gp.impl.individual.tree;

import java.util.ArrayList;
import java.util.List;

public enum Tokenizer {;
    static List<Token> tokenize(String source) {
        final List<Token> tokens = new ArrayList<>();
        int pos = 0;

        while (pos < source.length()) {
            final char c = source.charAt(pos);

            switch (c) {
                case char ch when Character.isWhitespace(ch) -> {}
                case '(' -> tokens.add(LeftParen.INSTANCE);
                case ')' -> tokens.add(RightParen.INSTANCE);
                default -> {
                    final int end = nextDelimiter(source, pos);

                    tokens.add(new Atom(source.substring(pos, end)));
                    pos = end - 1;
                }
            }

            pos++;
        }

        return tokens;
    }

    private static int nextDelimiter(String source, int start) {
        for (int i = start; i < source.length(); i++) {
            if (Character.isWhitespace(source.charAt(i))
                || source.charAt(i) == '('
                || source.charAt(i) == ')') {
                return i;
            }
        }

        return source.length();
    }
}
