package academy.cashbackmerge;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class Board {
    public static final int DEFAULT_SIZE = 4;

    private static final int HASH_MULTIPLIER = 31;
    private final int size;
    private final Tile[][] grid;

    // создает пустое игровое поле
    public Board(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Размер поля должен быть положительным, получено: " + size);
        }
        this.size = size;
        this.grid = new Tile[size][size];
    }

    public int getSize() {
        return size;
    }
    // Возвращает плитку по указанным координатам или null, если клетка пуста
    public @Nullable Tile getTile(int row, int col) {
        checkCoordinates(row, col);
        return grid[row][col];
    }
    // Возвращает плитку по позиции
    public @Nullable Tile getTile(Position position) {
        return getTile(position.row(), position.col());
    }
    // Устанавливает плитку в указанную клетку (или очищает клетку, если передан null)
    public void setTile(int row, int col, @Nullable Tile tile) {
        checkCoordinates(row, col);
        grid[row][col] = tile;
    }
    // Проверяет, пуста ли указанная клетка
    public boolean isEmpty(int row, int col) {
        return getTile(row, col) == null;
    }
    // Возвращает список всех свободных координат на поле
    public List<Position> getEmptyPositions() {
        List<Position> emptyPositions = new ArrayList<>();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (grid[r][c] == null) {
                    emptyPositions.add(new Position(r, c));
                }
            }
        }
        return emptyPositions;
    }
    // Форматирует состояние поля в человекочитаемый текст
    public String render() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < size; r++) {
            sb.append("|");
            for (int c = 0; c < size; c++) {
                Tile tile = grid[r][c];
                if (tile == null) {
                    sb.append("   .  |");
                } else {
                    sb.append(String.format(" %3d%% |", tile.value()));
                }
            }
            sb.append(System.lineSeparator());
        }
        return sb.toString();
    }

    private void checkCoordinates(int row, int col) {
        if (row < 0 || row >= size || col < 0 || col >= size) {
            throw new IndexOutOfBoundsException(
                    String.format("Координаты (%d, %d) выходят за пределы поля %dx%d", row, col, size, size));
        }
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Board other)) {
            return false;
        }
        return size == other.size && Arrays.deepEquals(grid, other.grid);
    }

    @Override
    public int hashCode() {
        int result = Integer.hashCode(size);
        result = 31 * result + Arrays.deepHashCode(grid);
        return result;
    }

    @Override
    public String toString() {
        return render();
    }
}
