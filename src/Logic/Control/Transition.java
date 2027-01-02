package Logic.Control;

import java.util.function.BooleanSupplier;

public class Transition {
    State from, to;
    BooleanSupplier condition;
    int priority; //less is more important

    public Transition(State a, State b, BooleanSupplier condition, int priority) {
        this.from = a;
        this.to = b;
        this.condition = condition;
        this.priority = priority;
    }

    boolean activate() {
        return this.condition.getAsBoolean();
    }

    void setup() {} //nothing by default
}