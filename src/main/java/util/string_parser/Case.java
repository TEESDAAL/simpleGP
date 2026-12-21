package util.string_parser;

public interface Case<Input, Output> {
    boolean matches(Input input);
    Output apply(Input input);
}
