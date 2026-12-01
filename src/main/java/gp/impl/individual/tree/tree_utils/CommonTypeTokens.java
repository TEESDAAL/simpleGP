package gp.impl.individual.tree.tree_utils;

import com.google.common.reflect.TypeToken;

public enum CommonTypeTokens {;
    public static final TypeToken<Void> VOID = new TypeToken<>() {};
    public static final TypeToken<Object> ANY = new TypeToken<>() {};
    public static final TypeToken<Object> OBJECT = new TypeToken<>() {};
    public static final TypeToken<Integer> INT = new TypeToken<>() {};
    public static final TypeToken<Long> LONG = new TypeToken<>() {};
    public static final TypeToken<Double> DOUBLE = new TypeToken<>() {};
    public static final TypeToken<Float> FLOAT = new TypeToken<>() {};
    public static final TypeToken<Number> NUM = new TypeToken<>() {};
    public static final TypeToken<String> STR = new TypeToken<>() {};
    public static final TypeToken<Character> CHAR = new TypeToken<>() {};
    public static final TypeToken<Boolean> BOOL = new TypeToken<>() {};
}
