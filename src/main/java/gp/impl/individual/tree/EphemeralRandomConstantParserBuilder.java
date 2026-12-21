package gp.impl.individual.tree;

import util.result.FallibleFunction;

public interface EphemeralRandomConstantParserBuilder<T> {
    static <T> EphemeralRandomConstantParserBuilder<T> anyOf() {
        throw new UnsupportedOperationException("TODO");
    }
    <R> EphemeralRandomConstantParserBuilder<T> then(FallibleFunction<String, R> parsingFunction);
    EphemeralRandomConstantParser<T> build();
}
