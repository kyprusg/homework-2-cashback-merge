package academy.cashbackmerge.mandatory.mr2;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import academy.cashbackmerge.Board;
import academy.cashbackmerge.CampaignConfig;
import academy.cashbackmerge.Direction;
import academy.cashbackmerge.GameSession;
import academy.cashbackmerge.MoveResult;
import academy.cashbackmerge.SpawnRule;
import academy.cashbackmerge.Tile;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: движок ходов — что считается ходом и что после него происходит. */
@DisplayName("MR2. Движок ходов")
class MoveEngineTest {

    private static CampaignConfig createTestConfig(int movesLimit) {
        return new CampaignConfig(
                Board.DEFAULT_SIZE,
                movesLimit,
                List.of(new SpawnRule("1", BigDecimal.ONE)),
                null,
                "32",
                new BigDecimal("0.20"));
    }

    @Test
    @DisplayName("Невалидный ход не меняет поле, не тратит ход и не создаёт плитку")
    void invalidMoveChangesNothing() {
        Board board = new Board(Board.DEFAULT_SIZE);
        // Ставим одну плитку в левый верхний угол (0, 0)
        board.setTile(0, 0, new Tile(2));
        Board snapshotBefore = new Board(board);

        GameSession session = new GameSession(createTestConfig(10), board, 42L);

        // Сдвиг влево или вверх ничего не может сдвинуть
        MoveResult result = session.applyMove(Direction.LEFT);

        assertThat(result.valid()).isFalse();
        assertThat(result.movesRemaining()).isEqualTo(10);
        assertThat(session.getMovesRemaining()).isEqualTo(10);
        assertThat(session.getBoard()).isEqualTo(snapshotBefore);
        assertThat(countTiles(session.getBoard())).isEqualTo(1);
    }

    @Test
    @DisplayName("После валидного хода появляется ровно одна новая плитка")
    void validMoveSpawnsExactlyOneTile() {
        Board board = new Board(Board.DEFAULT_SIZE);
        // Ставим одну плитку в (0, 0), чтобы ход ВПРАВО был валидным без слияний
        board.setTile(0, 0, new Tile(2));

        GameSession session = new GameSession(createTestConfig(10), board, 42L);

        MoveResult result = session.applyMove(Direction.RIGHT);

        assertThat(result.valid()).isTrue();
        assertThat(session.getMovesRemaining()).isEqualTo(9);
        // Была 1 плитка, сдвинулась вправо + заспавнилась ровно 1 новая = итого 2 плитки
        assertThat(countTiles(session.getBoard())).isEqualTo(2);
    }

    @Test
    @DisplayName("После N валидных ходов игра завершена")
    void gameEndsAfterMovesLimit() {
        Board board = new Board(Board.DEFAULT_SIZE);
        board.setTile(0, 0, new Tile(2));

        // Лимит всего в 2 хода
        GameSession session = new GameSession(createTestConfig(2), board, 42L);

        MoveResult firstMove = session.applyMove(Direction.RIGHT);
        assertThat(firstMove.valid()).isTrue();
        assertThat(firstMove.gameOver()).isFalse();
        assertThat(session.isGameOver()).isFalse();

        MoveResult secondMove = session.applyMove(Direction.DOWN);
        assertThat(secondMove.valid()).isTrue();
        assertThat(secondMove.movesRemaining()).isZero();
        assertThat(secondMove.gameOver()).isTrue();
        assertThat(session.isGameOver()).isTrue();
    }

    @Test
    @DisplayName("Достижение плитки 32% не заканчивает игру — доигрываем до лимита ходов")
    void reachingMaxTileDoesNotEndGame() {
        Board board = new Board(Board.DEFAULT_SIZE);
        // Ставим две плитки по 16%, которые при сдвиге влево дадут 32%
        board.setTile(0, 0, new Tile(16));
        board.setTile(0, 1, new Tile(16));

        GameSession session = new GameSession(createTestConfig(5), board, 42L);

        MoveResult result = session.applyMove(Direction.LEFT);

        assertThat(result.valid()).isTrue();
        assertThat(session.getBoard().getTile(0, 0)).isEqualTo(new Tile(32));
        assertThat(session.getBoard().getMaxTileValue()).isEqualTo(32);
        // Ходы еще остались (4 из 5), поэтому игра НЕ должна заканчиваться
        assertThat(result.gameOver()).isFalse();
        assertThat(session.isGameOver()).isFalse();
    }

    @Test
    @DisplayName("Score считается по правилам и растёт только при слияниях")
    void scoreIsCalculatedOnMerges() {
        Board board = new Board(Board.DEFAULT_SIZE);
        board.setTile(0, 0, new Tile(2));
        board.setTile(0, 1, new Tile(2));

        GameSession session = new GameSession(createTestConfig(10), board, 42L);

        // 1. Ход со слиянием 2 + 2 -> 4: счет должен вырасти на 4
        MoveResult mergeMove = session.applyMove(Direction.LEFT);
        assertThat(mergeMove.valid()).isTrue();
        assertThat(mergeMove.scoreGained()).isEqualTo(4);
        assertThat(session.getScore()).isEqualTo(4);

        // 2. Ход без слияний: создадим отдельную доску с одной плиткой 4
        Board singleTileBoard = new Board(Board.DEFAULT_SIZE);
        singleTileBoard.setTile(0, 0, new Tile(4));
        GameSession sessionNoMerge = new GameSession(createTestConfig(10), singleTileBoard, 42L);

        MoveResult slideOnlyMove = sessionNoMerge.applyMove(Direction.RIGHT);
        assertThat(slideOnlyMove.valid()).isTrue();
        assertThat(slideOnlyMove.scoreGained()).isZero();
        assertThat(sessionNoMerge.getScore()).isZero();
    }

    private static int countTiles(Board board) {
        int totalCells = board.getSize() * board.getSize();
        return totalCells - board.getEmptyPositions().size();
    }
}
