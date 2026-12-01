package gp;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A utility class for performing chained GP reasoning.
 *
 * @param population The thing that gets changed over the pipeline.
 * @param <T>        Type of population.
 */
public record GPPipeline<T>(T population) {

    /**
     * Create the initial Step in the pipeline.
     *
     * @param initializer The thing to start the pipeline.
     * @param <T>         The initial type.
     * @return The first step of the pipeline.
     */
    public static <T> GPPipeline<T> start(Supplier<? extends T> initializer) {
        return new GPPipeline<>(initializer.get());
    }

    /**
     * Create the initial Step in the pipeline.
     *
     * @param value The value at the start the pipeline.
     * @param <T>   The initial type.
     * @return The first step of the pipeline.
     */
    public static <T> GPPipeline<T> of(T value) {
        return new GPPipeline<>(value);
    }

    /**
     * Create the next step in the pipeline.
     *
     * @param step a function to take you from the one step to the next.
     * @param <U>  The type after the step is applied.
     * @return The new pipeline.
     */
    public <U> GPPipeline<U> then(Function<? super T, ? extends U> step) {
        return GPPipeline.of(step.apply(this.population));
    }

    /**
     * Repeat a pipeline until the termination criteria is satisfied.
     *
     * @param until When to stop iterating
     * @param block The steps to take
     * @return The result after the iteration
     */
    public GPPipeline<T> repeat(
            TerminationCriterion<T> until,
            IterationPipeLine<T> block
    ) {
        GPPipeline<T> result = this;
        int iterations = 0;
        while (!until.shouldTerminate(iterations, result.population)) {
            iterations += 1;
            result = block.iterate(iterations, result);
        }
        return result;
    }

    /**
     * Finishes the pipeline and returns the result.
     *
     * @return The population value
     */
    public T finish() {
        return this.population;
    }
}
