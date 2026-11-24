package gp.impl.statistic.csv_utils;

import gp.Population;

import java.util.function.BiFunction;
import java.util.function.Function;

public interface CSVEntriesTemplateBuilder<S, R> {
    CSVEntriesTemplateBuilder<S, R> addTemplate(
            String name,
            Function<S, R> innerFunction
    );
}

record CSVEntriesTemplateBuilderImpl<T, S, R>(
        Function<Function<S, R>, BiFunction<Integer, Population<T>, Object>> context,
        CSVEntriesBuilder<T> parent
) implements CSVEntriesTemplateBuilder<S, R> {
    @Override
    public CSVEntriesTemplateBuilder<S, R> addTemplate(
            String name,
            Function<S, R> innerFunction
    ) {
        parent.addStr(
                name,
                context.apply(innerFunction)
        );
        return this;
    }
}
