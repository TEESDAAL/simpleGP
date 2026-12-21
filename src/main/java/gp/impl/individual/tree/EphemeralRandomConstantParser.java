package gp.impl.individual.tree;

import java.util.stream.Stream;

public interface EphemeralRandomConstantParser<T> {
    static <T> EphemeralRandomConstantParser<T> defaultParser() {
        return EphemeralRandomConstantParserBuilder.<T>anyOf()
                .then(Double::parseDouble)
                .then(Float::parseFloat)
                .then(Long::parseLong)
                .then(Integer::parseInt)
                .then(Boolean::parseBoolean)
                .build();
    }

    static <T> EphemeralRandomConstantParser<T> noEphemeralConstants() {
        return _ -> Stream.of();
    }

    /**
     * Produce all possible terminal reconstructions of this string,
     * These will be filtered down based on their types later on.
     * @param string The input string to parse
     * @return All valid ephemeral constant reconstructions of the input string.
     */
    Stream<? extends Terminal<T, ?>> parse(String string);
}
