package util.string_parser;

import util.ArrayUtils;

public sealed interface Slot permits NonEmpty, Any, OneOf {
    static Slot any() {
        return Any.INSTANCE;
    }
    static Slot nonEmpty() {
        return NonEmpty.INSTANCE;
    }
    static Slot oneOf(String... strings) {
        return new OneOf(strings);
    }

    boolean matches(String s);
}


enum Any implements Slot {
    INSTANCE;

    @Override
    public boolean matches(String s) {
        return true;
    }
}

enum NonEmpty implements Slot {
    INSTANCE;
    @Override
    public boolean matches(String s) {
        return !s.isEmpty();
    }
}


record OneOf(String[] options) implements Slot {
    @Override
    public boolean matches(String s) {
        return ArrayUtils.contains(options, s);
    }
}
