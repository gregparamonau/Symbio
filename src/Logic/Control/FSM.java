package Logic.Control;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

public class FSM {
    public State current_state;
    HashMap<String, State> states = new HashMap<>();
    ArrayList<Transition> defaults = new ArrayList<>(), premium = new ArrayList<>();

    public FSM() {}

    public void update() {
        this.current_state.update();
        this.current_state.frame_count++;

        Transition temp = this.check_transitions(this.premium);
        if (temp == null) temp = this.current_state.check_transitions();
        if (temp == null) temp = this.check_transitions(this.defaults);

        this.use_transition(temp);
    }

    public void start(String in) {
        this.current_state = this.states.get(in);
        this.current_state.enter();
    }

    public void add(State in) {
        states.put(in.name, in);
    }

    void add(Transition in, boolean premium) {
        ArrayList<Transition> fromt = in.from == null ? (premium ? this.premium : this.defaults) : states.get(in.from.name).transitions;

        Comparator<Transition> temp = Comparator.comparingInt(t -> t.priority);
        int index = Collections.binarySearch(fromt, in, temp);
        if (index < 0) index = -(index + 1);

        fromt.add(index, in);
    }

    Transition check_transitions(ArrayList<Transition> in) {
        for (Transition i: in) {
            if (i.to.equals(this.current_state)) continue;

            if (i.activate()) {
                return i;
            }
        }
        return null;
    }

    void use_transition(Transition in) {
        if (in == null) return;

        this.current_state.exit();
        in.setup();
        this.current_state = in.to;
        this.current_state.frame_count = 0;
        this.current_state.enter();
    }

}
