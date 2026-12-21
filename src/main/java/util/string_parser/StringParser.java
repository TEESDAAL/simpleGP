package util.string_parser;

public interface StringParser<T> {
    static <T> IncompleteStringParser<T> of() {
        return new IncompleteStringParserImpl<>();
    }
    
    T parse(String stringToParse);
}
