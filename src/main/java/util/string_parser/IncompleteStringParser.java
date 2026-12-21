package util.string_parser;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public interface IncompleteStringParser<T> {
    IncompleteStringParser<T> when(
            String left,
            Slot slot,
            String right,
            Function<UnaryCase<String, String>, UnaryCase<String, T>> armMaker
    );

    default IncompleteStringParser<T> when(
            String left,
            Slot slot,
            Function<UnaryCase<String, String>, UnaryCase<String, T>> armMaker
    ) {
        return this.when(left, slot, "", armMaker);
    }

    default IncompleteStringParser<T> when(
            Slot slot,
            String right,
            Function<UnaryCase<String, String>, UnaryCase<String, T>> armMaker
    ) {
        return this.when("", slot, right, armMaker);
    }

    default IncompleteStringParser<T> when(
            Slot slot,
            Function<UnaryCase<String, String>, UnaryCase<String, T>> armMaker
    ) {
        return this.when("", slot, "", armMaker);
    }

    StringParser<T> otherwise(Function<String, T> fallback);
}

record StringParserImpl<Output>(
        List<Case<String, Output>> cases,
        Function<String, Output> fallback
) implements StringParser<Output> {

    @Override
    public Output parse(String stringToParse) {
        for (final Case<String, Output> arm : cases) {
            if (arm.matches(stringToParse)) {
                return arm.apply(stringToParse);
            }
        }
        return fallback.apply(stringToParse);
    }
}

final class IncompleteStringParserImpl<T> implements IncompleteStringParser<T> {
    final ArrayList<Case<String, T>> cases = new ArrayList<>();

    @Override
    public IncompleteStringParser<T> when(
            String left,
            Slot slot,
            String right,
            Function<UnaryCase<String, String>, UnaryCase<String, T>> armMaker
    ) {
        final Predicate<String> matches = s -> {
            if (!s.startsWith(left) || !s.endsWith(right)) {
                return false;
            }
            s = s.substring(
                    left.length(),
                    s.length() - right.length()
            );
            return slot.matches(s);
        };

        this.cases.add(armMaker.apply(new UnaryCaseImpl<>(
                Function.identity(),
                matches
        )));

        return this;
    }

    @Override
    public StringParser<T> otherwise(Function<String, T> fallback) {
        return new StringParserImpl<>(
                cases,
                fallback
        );
    }
}
