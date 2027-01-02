package Logic.Control;

import java.util.ArrayList;

public abstract class State {
    public String name;
    int frame_count = 0;
    ArrayList<Transition> transitions = new ArrayList<>();

    public State(String in) {this.name = in;}

    //functions
    public void enter() {}
    public abstract void update();
    public void exit() {}

    Transition check_transitions() {
        for (Transition i: this.transitions) {
            if (i.activate()) {
                return i;
            }
        }
        return null;
    }
}