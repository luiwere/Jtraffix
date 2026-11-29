package jraffic.model;

/** A two-state traffic light: red or green. */
public final class TrafficLight {

    public enum State {
        RED,
        GREEN
    }

    private State state = State.RED;

    public State state() {
        return state;
    }

    public boolean isRed() {
        return state == State.RED;
    }

    public boolean isGreen() {
        return state == State.GREEN;
    }

    public void setState(State state) {
        this.state = state;
    }
}
