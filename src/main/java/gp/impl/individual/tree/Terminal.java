package gp.impl.individual.tree;

import com.google.common.reflect.TypeToken;
import gp.impl.individual.tree.non_terminals.TypeAlignmentChecker;
import gp.impl.individual.tree.tree_utils.TreeVisitor;
import gp.impl.individual.tree.tree_utils.TreeVisitorUnknownReturnType;
import util.Updater;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Stream;

public final class Terminal<
        T, R
> implements Node<T, R, Terminal<T, R>> {
    private record Key<T, R>(
            String name,
            Function<T, R> extractor,
            TypeToken<R> returnType
    ) {}
    private static final ConcurrentHashMap<
            Key<?, ?>,
            Terminal<?, ?>
    > CACHE = new ConcurrentHashMap<>();

    private final String name;
    private final Function<T, R> extractor;
    private final TypeToken<R> returnType;

    private Terminal(
            String name,
            Function<T, R> extractor,
            TypeToken<R> returnType
    ) {
        this.name = name;
        this.extractor = extractor;
        this.returnType = returnType;
    }

    @SuppressWarnings("unchecked")
    public static <T, R> Terminal<T, R> of(
            String name,
            Function<T, R> extractor,
            TypeToken<R> returnType
    ) {
        return (Terminal<T, R>) CACHE.computeIfAbsent(
                new Key<>(name, extractor, returnType),
                k -> new Terminal<>(name, extractor, returnType)
        );
    }

    public Function<T, R> extractor() {
        return extractor;
    }

    public Terminal<T, R> withName(String newName) {
        return Terminal.of(newName, this.extractor, this.returnType);
    }

    public Terminal<T, R> replaceName(Updater<String> updater) {
        return this.withName(updater.apply(this.name));
    }

    public Terminal<T, R> withExtractor(Function<T, R> newExtractor) {
        return Terminal.of(this.name, newExtractor, this.returnType);
    }

    public Terminal<T, R> replaceExtractor(
            Function<
                    Function<T, R>,
                    Function<T, R>
            > updater
    ) {
        return this.withExtractor(updater.apply(this.extractor));
    }

    @Override
    public Terminal<T, R> self() {
        return this;
    }

    @Override
    public R evaluate(T terminals) {
        return this.extractor.apply(terminals);
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public TypeToken<R> returnType() {
        return returnType;
    }

    @Override
    public <U> U visit(TreeVisitor<T, R, U> visitor) {
        return visitor.terminal(this);
    }

    @Override
    public <U> U visit(TreeVisitorUnknownReturnType<T, U> visitor) {
        return visitor.terminal(this);
    }

    @Override
    public Stream<Node<T, ?, ?>> stream() {
        return Stream.of(this);
    }

    @Override
    public int depth() {
        return 1;
    }

    @Override
    public int size() {
        return 1;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <NewR> Optional<Terminal<T, NewR>> castToReturnType(
            TypeToken<NewR> returnType
    ) {
        if (TypeAlignmentChecker.castIsSafe(
                this.returnType,
                returnType
        )) {
            return Optional.of((Terminal<T, NewR>) this);
        }

        return Optional.empty();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <NewR> Terminal<T, NewR> castToReturnTypeOrThrow(TypeToken<NewR> returnType) {
        TypeAlignmentChecker.ensureCastIsSafe(
                this.returnType,
                returnType
        );
        return (Terminal<T, NewR>) this;
    }

    @Override
    public int numTerminals() {
        return 1;
    }
}
