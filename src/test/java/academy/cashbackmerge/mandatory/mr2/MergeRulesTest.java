package academy.cashbackmerge.mandatory.mr2;

import static org.junit.jupiter.api.Assertions.fail;
import static org.assertj.core.api.Assertions.assertThat;

import academy.cashbackmerge.Direction;
import academy.cashbackmerge.Board;
import academy.cashbackmerge.Tile;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Обязательные тесты: правила слияния плиток. */
@DisplayName("MR2. Слияние плиток")
class MergeRulesTest {

    @ParameterizedTest
    @CsvSource({
        "'1,1,.,.', '2,.,.,.'",
        "'1,1,1,.', '2,1,.,.'",
        "'1,1,1,1', '2,2,.,.'",
        "'2,2,4,4', '4,8,.,.'",
    })
    @DisplayName("Сдвиг влево: {0} -> {1}")
    void rowShiftsLeftAndMerges(String before, String expected) {
        Board board = boardFromRow(before);
        board.slideAndMerge(Direction.LEFT);
        assertThat(rowToString(board, 0)).isEqualTo(expected);
    }

    @Test
    @Disabled("MR2: реализуй тест и удали эту строку")
    @DisplayName("Одна плитка не сливается дважды за ход: [1,1,2,.] -> [2,2,.,.]")
    void tileDoesNotMergeTwiceInOneMove() {
        Board board = boardFromRow("1,1,2,.");
        int scoreGained = board.slideAndMerge(Direction.LEFT);
        assertThat(rowToString(board, 0)).isEqualTo("2,2,.,.");
        assertThat(scoreGained).isEqualTo(2);
    }

    @Test
    @DisplayName("Слияние работает во всех четырёх направлениях")
    void mergeWorksInAllDirections() {
        // 1. Влево (LEFT)
        Board leftBoard = new Board(Board.DEFAULT_SIZE);
        leftBoard.setTile(0, 0, new Tile(2));
        leftBoard.setTile(0, 2, new Tile(2));
        leftBoard.slideAndMerge(Direction.LEFT);
        assertThat(leftBoard.getTile(0, 0)).isEqualTo(new Tile(4));
        assertThat(leftBoard.getTile(0, 2)).isNull();

        // 2. Вправо (RIGHT)
        Board rightBoard = new Board(Board.DEFAULT_SIZE);
        rightBoard.setTile(0, 0, new Tile(2));
        rightBoard.setTile(0, 2, new Tile(2));
        rightBoard.slideAndMerge(Direction.RIGHT);
        assertThat(rightBoard.getTile(0, 3)).isEqualTo(new Tile(4));
        assertThat(rightBoard.getTile(0, 0)).isNull();

        // 3. Вверх (UP)
        Board upBoard = new Board(Board.DEFAULT_SIZE);
        upBoard.setTile(1, 0, new Tile(4));
        upBoard.setTile(3, 0, new Tile(4));
        upBoard.slideAndMerge(Direction.UP);
        assertThat(upBoard.getTile(0, 0)).isEqualTo(new Tile(8));
        assertThat(upBoard.getTile(3, 0)).isNull();

        // 4. Вниз (DOWN)
        Board downBoard = new Board(Board.DEFAULT_SIZE);
        downBoard.setTile(0, 1, new Tile(8));
        downBoard.setTile(2, 1, new Tile(8));
        downBoard.slideAndMerge(Direction.DOWN);
        assertThat(downBoard.getTile(3, 1)).isEqualTo(new Tile(16));
        assertThat(downBoard.getTile(0, 1)).isNull();
    }

    private static Board boardFromRow(String rowPattern) {
        String[] tokens = rowPattern.split(",");
        Board board = new Board(tokens.length);
        for (int col = 0; col < tokens.length; col++) {
            String token = tokens[col].trim();
            if (!".".equals(token)) {
                board.setTile(0, col, new Tile(Integer.parseInt(token)));
            }
        }
        return board;
    }

    private static String rowToString(Board board, int row) {
        StringBuilder sb = new StringBuilder();
        for (int col = 0; col < board.getSize(); col++) {
            if (col > 0) {
                sb.append(",");
            }
            Tile tile = board.getTile(row, col);
            sb.append(tile == null ? "." : tile.value());
        }
        return sb.toString();
    }
}
