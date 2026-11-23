package academy.cashbackmerge;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class Board {
    public static final int DEFAULT_SIZE = 4;

    private static final int HASH_MULTIPLIER = 31;
    private static final int MERGE_MULTIPLIER = 2;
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

    // конструктор копирования поля
    public Board(Board other) {
        this.size = other.size;
        this.grid = new Tile[size][size];
        for (int r = 0; r < size; r++) {
            System.arraycopy(other.grid[r], 0, this.grid[r], 0, size);
        }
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

    // Устанавливает плитку по позиции
    public void setTile(Position position, @Nullable Tile tile) {
        setTile(position.row(), position.col(), tile);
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

    // выполняет сдвиг и слияние плиток в указанном направлении без спавна новой плитки
    public int slideAndMerge(Direction direction) {
        boolean boardChanged = false;
        int scoreGained = 0;

        for (int index = 0; index < size; index++) {
            Tile[] line = extractLine(index, direction);
            LineMergeResult result = mergeLine(line);
            if (result.changed()) {
                boardChanged = true;
            }
            scoreGained += result.score();
            writeLine(index, direction, result.mergedLine());
        }

        return boardChanged ? scoreGained : -1;
    }

    // Проверяет, есть ли на поле хотя бы один возможный валидный ход.
    public boolean hasAvailableMoves() {
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Tile current = grid[r][c];
                if (current == null) {
                    return true;
                }
                if (r + 1 < size && current.equals(grid[r + 1][c])) {
                    return true;
                }
                if (c + 1 < size && current.equals(grid[r][c + 1])) {
                    return true;
                }
            }
        }
        return false;
    }

    // Возвращает максимальный номинал плитки на поле (или 0, если поле пустое).
    public int getMaxTileValue() {
        int max = 0;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Tile tile = grid[r][c];
                if (tile != null && tile.value() > max) {
                    max = tile.value();
                }
            }
        }
        return max;
    }

    private Tile[] extractLine(int index, Direction direction) {
        Tile[] line = new Tile[size];
        for (int i = 0; i < size; i++) {
            line[i] = switch (direction) {
                case LEFT -> grid[index][i];
                case RIGHT -> grid[index][size - 1 - i];
                case UP -> grid[i][index];
                case DOWN -> grid[size - 1 - i][index];
            };
        }
        return line;
    }

    private void writeLine(int index, Direction direction, Tile[] line) {
        for (int i = 0; i < size; i++) {
            switch (direction) {
                case LEFT -> grid[index][i] = line[i];
                case RIGHT -> grid[index][size - 1 - i] = line[i];
                case UP -> grid[i][index] = line[i];
                case DOWN -> grid[size - 1 - i][index] = line[i];
            }
        }
    }

    private LineMergeResult mergeLine(Tile[] originalLine) {
        List<Tile> nonNullTiles = new ArrayList<>(size);
        for (Tile tile : originalLine) {
            if (tile != null) {
                nonNullTiles.add(tile);
            }
        }

        Tile[] newLine = new Tile[size];
        int targetIndex = 0;
        int score = 0;
        int i = 0;

        while (i < nonNullTiles.size()) {
            Tile current = nonNullTiles.get(i);
            if (i + 1 < nonNullTiles.size() && current.equals(nonNullTiles.get(i + 1))) {
                int mergedValue = current.value() * MERGE_MULTIPLIER;
                newLine[targetIndex++] = new Tile(mergedValue);
                score += mergedValue;
                i += MERGE_MULTIPLIER; // Пропускаем обе слившиеся плитки
            } else {
                newLine[targetIndex++] = current;
                i++;
            }
        }

        boolean changed = !Arrays.equals(originalLine, newLine);
        return new LineMergeResult(newLine, score, changed);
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
        result = HASH_MULTIPLIER * result + Arrays.deepHashCode(grid);
        return result;
    }

    @Override
    public String toString() {
        return render();
    }

    private record LineMergeResult(Tile[] mergedLine, int score, boolean changed) {}
}
