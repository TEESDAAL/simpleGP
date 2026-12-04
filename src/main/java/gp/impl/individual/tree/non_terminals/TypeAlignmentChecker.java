package gp.impl.individual.tree.non_terminals;

import com.google.common.reflect.TypeToken;
import util.Preconditions;
import util.sequence.Sequence;
import util.stream_util.StreamZipper;

public enum TypeAlignmentChecker {;

    public static void ensureTypesAlign(
            Sequence<?> inputList,
            Sequence<? extends TypeToken<?>> inputTypes
    ) {
        Preconditions.ensureTrue(
                inputList.size() == inputTypes.size(),
                "Wrong number of inputs, expected: "
                + inputTypes.size()
                + " but got: "
                + inputList.size()
        );
        // Warning: type erasure may cause this be incorrect
        Preconditions.ensureTrue(
                StreamZipper.zipOrThrow(
                        inputList.stream(),
                        inputTypes.stream(),
                        (inputValue, type) -> type.isSupertypeOf(inputValue.getClass())
                ).allMatch(t -> t),
                () -> "Types do not line up, expected: "
                      + inputTypes + ", but got: "
                      + inputList.stream().map(Object::getClass).toList()
        );
    }

    public static void ensureCastIsSafe(
            TypeToken<?> currentType,
            TypeToken<?> newReturnType
    ) {
        Preconditions.ensureTrue(
                currentType.isSubtypeOf(newReturnType),
                "Old type"
                + currentType
                + " is not compatible with new returnType "
                + newReturnType
                + ", must be a supertype."
        );
    }

    public static boolean castIsSafe(
            TypeToken<?> currentType,
            TypeToken<?> newReturnType
    ) {
        return currentType.isSubtypeOf(newReturnType);
    }
}
