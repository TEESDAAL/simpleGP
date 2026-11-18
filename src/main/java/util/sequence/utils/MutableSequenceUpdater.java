package util.sequence.utils;

import util.sequence.Sequence;

import java.util.ArrayList;
import java.util.Optional;

class MutableSequenceUpdater<
        T, Seq extends Sequence<T>
> implements SequenceUpdater<T, Seq> {
    final Sequence<T> sequence;
    final ArrayList<T> inner;
    final int index;

    MutableSequenceUpdater(int i, Seq sequence) {
        this.sequence = sequence;
        index = i;
        inner = new ArrayList<>(sequence.size());
        sequence.forEach(inner::add);
    }

    @Override
    public int currentIndex() {
        return this.index;
    }

    @Override
    public T get() {
        return inner.get(index);
    }

    @Override
    public Optional<SequenceUpdater<T, Seq>> to(int index) {
        if (0 > index || index >= sequence.size()) {
            return Optional.empty();
        }
        return Optional.of(this);
    }

    @Override
    public SequenceUpdater<T, Seq> replace(T newElement) {
        inner.set(index, newElement);
        return this;
    }

    @SuppressWarnings("unchecked")
    @Override
    public Seq applyUpdates() {
        return (Seq) sequence.enumeratedMap((i, _) -> inner.get(i));
    }
}
