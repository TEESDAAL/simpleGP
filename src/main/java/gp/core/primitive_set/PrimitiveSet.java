package gp.core.primitive_set;

import com.google.common.reflect.TypeToken;
import gp.core.initializer.EphemeralConstant;
import gp.core.initializer.TypedTerminal;
import gp.impl.individual.tree.NamedNodeFunction;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

public interface PrimitiveSet<T> {
    /**
     * Create a primitive set from a list of
     * terminals, ephemeralConstants, and NonTerminals.
     *
     * @param terminals          The Terminals
     * @param ephemeralConstants The ephemeralConstants
     * @param nonTerminals       The nonTerminals.
     * @param <T>                The terminal type.
     * @return A primitive set bundling terminals, ephemeralConstants, and NonTerminals.
     */
    static <T> PrimitiveSet<T> of(
            List<TypedTerminal<T, ?>> terminals,
            List<EphemeralConstant<?>> ephemeralConstants,
            List<NamedNodeFunction<?, ?>> nonTerminals
    ) {
        return new PrimitiveSetImpl<>(terminals, ephemeralConstants, nonTerminals);
    }

    /**
     * Returns the full terminal set including instantiated ephemeral constants.
     * Note: This means that if you have any ephemeral constants `this.terminals()`
     * may give different results when calling it.
     *
     * @return The full terminal set.
     */
    List<TypedTerminal<T, ?>> terminals();

    /**
     * @return the list of nonTerminals.
     */
    List<NamedNodeFunction<?, ?>> nonTerminals();

    /**
     * Return an array of all the terminals that return a value
     * that can be assigned to a given type (are that type or a subtype).
     * Note: All terminals will be returned if you pass in {@code TypeToken<Object>}.
     *
     * @param returnType The return type we want to filter by.
     * @param <R>        The desired return type.
     * @return An array of valid terminals
     */
    <R> TypedTerminal<T, R>[] terminalsOfType(TypeToken<R> returnType);

    /**
     * Return an array of all the non-terminals that return a value
     * that can be assigned to a given type (are that type or a subtype).
     * Note: All non-terminals will be returned if you pass in {@code TypeToken<Object>}.
     *
     * @param returnType The return type we want to filter by.
     * @param <R>        The desired return type.
     * @return An array of valid non-terminals.
     */
    <R> NamedNodeFunction<R, ?>[] validNonTerminals(TypeToken<R> returnType);

    /**
     * @return the number of terminals in this set.
     */
    default int numTerminals() {
        return terminals().size();
    }

    /**
     * @return the number of non-terminals in this set.
     */
    default int numNonTerminals() {
        return nonTerminals().size();
    }

    /**
     * @return the number of total terminals and non-terminals.
     */
    default int size() {
        return this.numTerminals() + this.numNonTerminals();
    }
}

@SuppressWarnings({"rawtypes", "unchecked"})
final class PrimitiveSetImpl<T> implements PrimitiveSet<T> {
    private final TypedTerminal<T, ?>[] terminals;
    private final NamedNodeFunction<?, ?>[] nonTerminals;
    private final EphemeralConstant<?>[] ephemeralConstants;

    private final Map<TypeToken<?>, NamedNodeFunction[]> nonterminalMap =
            new ConcurrentHashMap<>();

    PrimitiveSetImpl(
            List<TypedTerminal<T, ?>> terminals,
            List<EphemeralConstant<?>> ephemeralConstants,
            List<NamedNodeFunction<?, ?>> nonTerminals
    ) {
        assert terminals.stream().noneMatch(Objects::isNull)
                : "terminals cannot be null";
        assert ephemeralConstants.stream().noneMatch(Objects::isNull)
                : "ephemeral constants cannot be null";
        assert nonTerminals.stream().noneMatch(Objects::isNull)
                : "non-terminals cannot be null";

        this.terminals = terminals.toArray(TypedTerminal[]::new);
        this.nonTerminals = nonTerminals.toArray(NamedNodeFunction<?, ?>[]::new);
        this.ephemeralConstants = ephemeralConstants.toArray(EphemeralConstant[]::new);
    }

    @Override
    public <R> TypedTerminal<T, R>[] terminalsOfType(TypeToken<R> returnType) {
        return Stream.concat(
                        Arrays.stream(ephemeralConstants)
                                .filter(t -> t.returnType()
                                        .isSubtypeOf(returnType)
                                )
                                .map(EphemeralConstant::<T>instantiate),
                        Arrays.stream(terminals)
                                .filter(term -> term.returnType()
                                        .isSubtypeOf(returnType)
                                )
                ).map(term -> (TypedTerminal<T, R>) term)
                .toArray(TypedTerminal[]::new);
    }

    @Override
    public <R> NamedNodeFunction<R, ?>[] validNonTerminals(
            final TypeToken<R> returnType
    ) {
        return Arrays.stream(nonTerminals)
                .filter(nonTerm -> nonTerm.function().returnType().isSubtypeOf(
                        returnType
                ))
                .map(term -> (NamedNodeFunction<R, ?>) term)
                .toArray(NamedNodeFunction[]::new);
    }

    @Override
    public List<TypedTerminal<T, ?>> terminals() {
        return List.of(terminals);
    }

    @Override
    public List<NamedNodeFunction<?, ?>> nonTerminals() {
        return List.of(nonTerminals);
    }

    @Override
    public int numTerminals() {
        return terminals.length + ephemeralConstants.length;
    }

    @Override
    public int numNonTerminals() {
        return nonTerminals.length;
    }
}
