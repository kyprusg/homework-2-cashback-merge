package academy.cashbackmerge;

public record Tile(int value) {
    private static final int MIN_VALUE = 1;

    public Tile {
        if (value < MIN_VALUE) {
            throw new IllegalArgumentException(
                "Номинал кэшбэка должен быть строго положительным, получено: " + value
            );
        }
    }
}
