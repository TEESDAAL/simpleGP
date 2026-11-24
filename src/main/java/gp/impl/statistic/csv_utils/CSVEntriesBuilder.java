package gp.impl.statistic.csv_utils;

import gp.Population;
import gp.core.statistic.Statistic;
import util.Preconditions;
import util.Updater;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public interface CSVEntriesBuilder<T> {
    static <T> CSVEntriesBuilder<T> of(File outFile) {
        return new CSVEntriesBuilderImpl<>(outFile);
    }

    CSVEntriesBuilder<T> add(
            String name,
            BiFunction<Integer, Population<T>, String> statistic
    );

    /**
     * Sugar for {@link this#add(String, BiFunction)}
     * Note: this will call {@link T#toString()} for you,
     * if you don't want that use the {@link this#add(String, BiFunction)}.
     *
     * @param name      The name of the statistic,
     *                  i.e. what will be written to the first line in the CSV.
     * @param statistic A function which produces the value to log.
     * @return Self to continue building
     */
    CSVEntriesBuilder<T> addStr(
            String name,
            BiFunction<Integer, Population<T>, Object> statistic
    );

    /**
     * Add statistics that share some setup step from the original data.
     * Useful for precomputing potentially expensive setup steps.
     *
     * @param context            The function that takes the initial data to a new form.
     * @param subBuilderFunction The function which makes use of the sub-builder.
     * @param <R>                The intermediateType.
     * @return this to continue method chaining.
     */
    <R> CSVEntriesBuilder<T> addShared(
            BiFunction<Integer, Population<T>, R> context,
            Updater<CSVEntriesSubBuilder<R>> subBuilderFunction
    );

    <S, R> CSVEntriesBuilder<T> withTemplate(
            Function<Function<S, R>, BiFunction<Integer, Population<T>, Object>> context,
            Updater<CSVEntriesTemplateBuilder<S, R>> subBuilderFunction
    );

    Function<Integer, Statistic<T, String>> build();
}

final class CSVEntriesBuilderImpl<T> implements CSVEntriesBuilder<T> {
    Map<
            String,
            BiFunction<Integer, Population<T>, String>
    > columnsGenerators = new LinkedHashMap<>();

    final File outFile;

    /**
     * Creates a new CSVRecorder with the given file and columns.
     *
     * @param outFile the file to write the CSV data to
     */
    CSVEntriesBuilderImpl(File outFile) {
        if (outFile.exists()) {
            Preconditions.ensureTrue(
                    outFile.length() == 0,
                    "File " + outFile.getPath()
                    + " exists and is not empty"
            );
        }
        this.outFile = outFile;
    }


    @Override
    public CSVEntriesBuilder<T> add(
            String name,
            BiFunction<Integer, Population<T>, String> statistic
    ) {
        if (columnsGenerators.containsKey(name)) {
            throw new IllegalArgumentException(
                    "A column with " + name
                    + " is already being written to the csv"
            );
        }

        this.columnsGenerators.put(name, statistic);
        return this;
    }

    @Override
    public CSVEntriesBuilder<T> addStr(
            String name,
            BiFunction<Integer, Population<T>, Object> statistic
    ) {
        return this.add(name, statistic.andThen(Object::toString));
    }

    @Override
    public <R> CSVEntriesBuilder<T> addShared(
            BiFunction<Integer, Population<T>, R> context,
            Updater<CSVEntriesSubBuilder<R>> subBuilderFunction
    ) {
        subBuilderFunction.apply(new CSVEntriesSubBuilderImpl<>(
                context,
                this
        ));

        return this;
    }

    @Override
    public <S, R> CSVEntriesBuilder<T> withTemplate(
            Function<Function<S, R>, BiFunction<Integer, Population<T>, Object>> context,
            Updater<CSVEntriesTemplateBuilder<S, R>> subBuilderFunction
    ) {
        subBuilderFunction.apply(new CSVEntriesTemplateBuilderImpl<>(
                context,
                this
        ));

        return this;
    }

    @Override
    public Function<Integer, Statistic<T, String>> build() {
        writeOrThrow(
                outFile,
                String.join(",", columnsGenerators.keySet())
        );

        return i -> new Statistic<>() {
            @Override
            public String statistic(Population<T> population) {
                return "\n"+columnsGenerators.values().stream()
                        .map(generator -> generator.apply(i, population))
                        .collect(Collectors.joining(", "));
            }

            @Override
            public Consumer<String> log() {
                return s -> writeOrThrow(outFile, s);
            }
        };
    }

    static void writeOrThrow(File outFile, String string) {
        try {
            Files.writeString(
                    outFile.toPath(),
                    string,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }
}
