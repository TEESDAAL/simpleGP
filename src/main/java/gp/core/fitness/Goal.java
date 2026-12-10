package gp.core.fitness;


public sealed interface Goal permits Goal.Minimise, Goal.Maximise {
    static Minimise minimise() {
        return Minimise.INSTANCE;
    }
    static  Maximise maximise() {
        return Maximise.INSTANCE;
    }

    final class Minimise implements Goal {
        private static final Minimise INSTANCE = new Minimise();
        private Minimise() {}

    }

     final class Maximise implements Goal {
        private static final Maximise INSTANCE = new Maximise();
        private Maximise() {}
    }
}
