package gp.impl.statistic.csv_utils;

import gp.Population;
import util.Updater;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

class CSVEntriesSubBuilderImpl<T, S> implements CSVEntriesSubBuilder<S> {
    private record Key<T>(Integer generation, Population<T> pop) {}
    private final BiFunction<Integer, Population<T>, S> context;
    private final CSVEntriesBuilder<T> parent;
    // XXX: this may change, hashing a population seems slow
    private final Map<Key<T>, S> contextCache = new HashMap<>();

    CSVEntriesSubBuilderImpl(
            BiFunction<Integer, Population<T>, S> context,
            CSVEntriesBuilder<T> parent
    ) {
        this.context = context;
        this.parent = parent;
    }

    @Override
    public CSVEntriesSubBuilder<S> add(
            String name,
            Function<S, String> statistic
    ) {
        this.parent.add(
                name,
                (gen, pop) -> statistic.apply(contextCache.computeIfAbsent(
                        new Key<>(gen, pop),
                        _ -> context.apply(gen, pop)
                ))
        );

        return this;
    }

    @Override
    public CSVEntriesSubBuilder<S> addStr(
            String name,
            Function<S, Object> statistic
    ) {
        this.parent.addStr(
                name,
                (gen, pop) -> statistic.apply(contextCache.computeIfAbsent(
                        new Key<>(gen, pop),
                        _ -> context.apply(gen, pop)
                ))
        );

        return this;
    }

    @Override
    public <R> CSVEntriesSubBuilder<S> addShared(
            Function<S, R> context,
            Updater<CSVEntriesSubBuilder<R>> subBuilderFunction
    ) {
        subBuilderFunction.apply(new CSVEntriesSubBuilderImpl<>(
                (gen, pop) -> context.apply(contextCache.computeIfAbsent(
                        new Key<>(gen, pop),
                        _ -> this.context.apply(gen, pop)
                )),
                parent
        ));

        return this;
    }
}
