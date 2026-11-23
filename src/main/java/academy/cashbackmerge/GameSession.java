package academy.cashbackmerge;

import java.util.List;
import java.util.Random;

// Игровая сессия: управляет ходами, спавном плиток и детерминированным состоянием.
public final class GameSession {
    public static final int INITIAL_TILES_COUNT = 2;

    private final CampaignConfig config;
    private final Board board;
    private final Random random;
    private final TileSpawner tileSpawner;
    private int movesRemaining;
    private int score;

    // Создает новую игровую сессию с детерминированным генератором случайных чисел по seed.
    public GameSession(CampaignConfig config, long seed) {
        ConfigLoader.validate(config);
        this.config = config;
        this.board = new Board(config.boardSize());
        this.random = new Random(seed);
        this.tileSpawner = new TileSpawner(config);
        this.movesRemaining = config.movesLimit();

        initializeInitialBoard();
    }

    // Создает игровую сессию с заранее подготовленным полем (удобно для тестирования)
    public GameSession(CampaignConfig config, Board board, long seed) {
        ConfigLoader.validate(config);
        this.config = config;
        this.board = board;
        this.random = new Random(seed);
        this.tileSpawner = new TileSpawner(config);
        this.movesRemaining = config.movesLimit();
        this.score = 0;
    }

    // Применяет ход игрока в заданном направлении
    public MoveResult applyMove(Direction direction) {
        if (isGameOver()) {
            return new MoveResult(false, 0, score, movesRemaining, true);
        }

        int scoreGained = board.slideAndMerge(direction);
        if (scoreGained < 0) {
            // Ход невалиден: ничего не сдвинулось и не слилось
            return new MoveResult(false, 0, score, movesRemaining, isGameOver());
        }

        // Ход валиден: начисляем очки, списываем ход и спавним ровно 1 плитку
        score += scoreGained;
        movesRemaining--;
        spawnTile();

        return new MoveResult(true, scoreGained, score, movesRemaining, isGameOver());
    }

    // Проверяет, завершена ли игра (закончились ходы или нет возможных сдвигов на поле)
    // Достижение максимальной плитки (32%) игру НЕ заканчивает!
    public boolean isGameOver() {
        return movesRemaining <= 0 || !board.hasAvailableMoves();
    }

    // Возвращает текущее игровое поле.
    public Board getBoard() {
        return board;
    }

    // Возвращает оставшееся число ходов.
    public int getMovesRemaining() {
        return movesRemaining;
    }

    // Возвращает конфигурацию кампании.
    public CampaignConfig getConfig() {
        return config;
    }

    public int getScore() {
        return score;
    }

    // Спавнит случайную плитку в одной из свободных клеток по правилам spawnRules.
    public boolean spawnTile() {
        List<Position> emptyPositions = board.getEmptyPositions();
        if (emptyPositions.isEmpty()) {
            return false;
        }

        Position chosenPosition = emptyPositions.get(random.nextInt(emptyPositions.size()));
        Tile tileToSpawn = tileSpawner.rollTile(random);
        board.setTile(chosenPosition.row(), chosenPosition.col(), tileToSpawn);
        return true;
    }

    private void initializeInitialBoard() {
        for (int i = 0; i < INITIAL_TILES_COUNT; i++) {
            spawnTile();
        }
    }
}
