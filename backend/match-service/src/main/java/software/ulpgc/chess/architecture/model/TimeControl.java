package software.ulpgc.chess.architecture.model;

public enum TimeControl {
    THREE_MINUTES(180),
    FIVE_MINUTES(300),
    TEN_MINUTES(600),
    THIRTY_MINUTES(1800);
    private final int value;

    TimeControl(int i) {
        this.value = i;
    }
    public int seconds()
    {
        return value;
    }
}
