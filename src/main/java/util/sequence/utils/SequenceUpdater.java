package util.sequence.utils;

import util.Preconditions;
import util.Updater;
import util.sequence.Sequence;

import java.util.Optional;

public interface SequenceUpdater<T, Seq extends Sequence<T>> {
    static <T, Seq extends Sequence<T>> SequenceUpdater<T, Seq> of(Seq sequence) {
        return new MutableSequenceUpdater<>(0, sequence);
    }
    int currentIndex();
    T get();
    Optional<SequenceUpdater<T, Seq>> to(int index);
    default Optional<SequenceUpdater<T, Seq>> left(int amount) {
        Preconditions.ensureTrue(
                amount >= 0,
                "Cannot take a negative number of steps."
                        + " Consider calling SequenceUpdater.right instead"
        );

        return this.to(this.currentIndex() - amount);
    }
    default Optional<SequenceUpdater<T, Seq>> right(int amount) {
        Preconditions.ensureTrue(
                amount >= 0,
                "Cannot take a negative number of steps."
                        + " Consider calling SequenceUpdater.left instead"
        );

        return this.to(this.currentIndex() + amount);
    }

    default Optional<SequenceUpdater<T, Seq>> left() {
        return this.left(1);
    }

    default Optional<SequenceUpdater<T, Seq>> right() {
        return this.right(1);
    }

    SequenceUpdater<T, Seq> replace(T newElement);

    default SequenceUpdater<T, Seq> update(Updater<T> updater) {
        return this.replace(updater.apply(this.get()));
    }

    Seq applyUpdates();
}
