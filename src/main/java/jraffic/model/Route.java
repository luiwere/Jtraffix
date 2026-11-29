package jraffic.model;

/** The fixed route a vehicle takes through the intersection. */
public enum Route {
    STRAIGHT("Straight"),
    LEFT("Left"),
    RIGHT("Right");

    private final String label;

    Route(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
