package gp.impl.statistic.csv_utils;

import util.Updater;

import java.util.function.Function;

public interface CSVEntriesSubBuilder<R> {
    CSVEntriesSubBuilder<R> add(
            String name,
            Function<R, String> statistic
    );

    /**
     * Sugar for {@link this#add(String, Function)}
     * Note: this will call {@link R#toString()} for you,
     * if you don't want that use the {@link this#add(String, Function)}.
     *
     * @param name      The name of the statistic,
     *                  i.e. what will be written to the first line in the CSV.
     * @param statistic A function which produces the value to log.
     * @return Self to continue building
     */
    CSVEntriesSubBuilder<R> addStr(
            String name,
            Function<R, Object> statistic
    );

    <S> CSVEntriesSubBuilder<R> addShared(
            Function<R, S> context,
            Updater<CSVEntriesSubBuilder<S>> subBuilderFunction
    );


}
