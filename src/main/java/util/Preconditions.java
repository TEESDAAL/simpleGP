package util;

import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * A simple assertion utility class.
 */
public enum Preconditions {;

    /**
     * Asserts that a condition is true. If it is not,
     * an IllegalArgumentException is thrown with the given message.
     *
     * @param condition the condition to check
     * @param message   the message to include in the error if the assertion fails
     * @throws IllegalArgumentException if the condition is false
     */
    public static void ensureTrue(boolean condition, String message)
            throws IllegalArgumentException {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Asserts that a condition is true. If it is not,
     * an IllegalArgumentException is thrown with the given message.
     * Use this method over
     * {@link Preconditions#ensureTrue(boolean, String)}
     *  if computing the error message string is expensive
     *
     * @param condition the condition to check
     * @param message   A supplier of the message to include in the error
     *                  if the assertion fails.
     * @throws IllegalArgumentException if the condition is false
     */
    public static void ensureTrue(boolean condition, Supplier<String> message)
            throws IllegalArgumentException {
        if (!condition) {
            throw new IllegalArgumentException(message.get());
        }
    }

    /**
     * Asserts that a condition is true, while passing through the value.
     * If the predicate returns true,
     * `value` is returned, otherwise an error is thrown.
     *
     * @param value     the value to check
     * @param condition the condition to check against
     * @param message   the error message to display if the condition is false
     * @param <T>       the type of the value
     * @return value if the condition is true
     * @throws IllegalArgumentException if the condition is false
     */
    public static <T> T ensureTrue(
            T value,
            Predicate<T> condition,
            Function<T, String> message
    ) throws IllegalArgumentException {
        if (!condition.test(value)) {
            throw new IllegalArgumentException(message.apply(value));
        }

        return value;
    }

    /**
     * Asserts that a condition is false.
     * If it is not, an IllegalArgumentException is thrown with the given message.
     *
     * @param condition the condition to check
     * @param message   the message to include in the error if the assertion fails
     * @throws IllegalArgumentException if the condition is true
     */
    public static void ensureFalse(boolean condition, String message)
            throws IllegalArgumentException {
        if (condition) {
            throw new IllegalArgumentException(message);
        }
    }


    /**
     * Asserts that a condition is false, while passing through the value.
     * If the predicate returns false, `value` is returned,
     * otherwise an error is thrown.
     *
     * @param value     the value to check
     * @param condition the condition to check against
     * @param message   the error message to display if the condition is true
     * @param <T>       the type of the value
     * @return value if the condition is false
     * @throws IllegalArgumentException if the condition is true
     */
    public static <T> T ensureFalse(
            T value,
            Predicate<T> condition,
            String message
    )
            throws IllegalArgumentException {
        if (condition.test(value)) {
            throw new IllegalArgumentException(message);
        }

        return value;
    }

    /**
     * Asserts that two values are equal.
     * If they are not, an IllegalArgumentException is thrown with the given message.
     *
     * @param expected the expected value
     * @param actual   the actual value
     * @param message  the message to include in the error if the assertion fails
     * @param <T>      the type of the values being compared
     * @throws IllegalArgumentException if the values are not equal
     */
    public static <T> void ensureEqual(
            T expected,
            T actual,
            String message
    ) throws IllegalArgumentException {
        if (expected == actual) {
            return;
        }

        if (expected == null || !expected.equals(actual)) {
            throw new IllegalArgumentException(
                    message
                            + " Expected: " + expected
                            + ", Actual: " + actual
            );
        }
    }

    /**
     * Require all given objects to be non-null.
     *
     * @param namedObjects A set of objects which shouldn't be null.
     */
    public static void ensureAllNonNull(Map<String, Object> namedObjects) {
        namedObjects.forEach(
                (name, obj) -> Objects.requireNonNull(
                        obj,
                        name + " cannot be null"
                )
        );
    }
}
