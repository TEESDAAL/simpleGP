package util.string_parser;

import java.util.function.Function;
import java.util.function.Predicate;

public sealed interface UnaryCase<
        Input,
        Output
> extends Case<Input, Output> permits UnaryCaseImpl {
    <NewOutput> UnaryCase<Input, NewOutput> map(Function<Output, NewOutput> mapper);
}


final class UnaryCaseImpl<Input, Output> implements UnaryCase<Input, Output> {
    final Function<Input, Output> mapper;
    final Predicate<Input> matches;
    UnaryCaseImpl(
            Function<Input, Output> mapper,
            Predicate<Input> matches
    ) {
        this.mapper = mapper;
        this.matches = matches;
    }

    @Override
    public <NewOutput> UnaryCase<Input, NewOutput> map(
            Function<Output, NewOutput> mapper
    ) {
        return new UnaryCaseImpl<>(
                this.mapper.andThen(mapper),
                this.matches
        );
    }

    @Override
    public boolean matches(Input input) {
        return this.matches.test(input);
    }

    @Override
    public Output apply(Input input) {
        return this.mapper.apply(input);
    }
}
