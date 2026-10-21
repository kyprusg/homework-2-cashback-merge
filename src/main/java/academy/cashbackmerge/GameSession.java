package academy.cashbackmerge;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

// Игровая сессия: управляет ходами, спавном плиток и детерминированным состоянием.
public final class GameSession {
    public static final int INITIAL_TILES_COUNT = 2;

    private final CampaignConfig config;
    private final Board board;
    private final Random random;
    private int movesRemaining;
    private int score;

    // Создает новую игровую сессию с детерминированным генератором случайных чисел по seed.
    public GameSession(CampaignConfig config, long seed) {
        ConfigLoader.validate(config);
        this.config = config;
        this.board = new Board(config.boardSize() > 0 ? config.boardSize() : Board.DEFAULT_SIZE);
        this.random = new Random(seed);
        this.movesRemaining = config.movesLimit();

        initializeInitialBoard();
    }

    // Создает игровую сессию с заранее подготовленным полем(удобно для тестирования)
    public GameSession(CampaignConfig config, Board board, long seed) {
        ConfigLoader.validate(config);
        this.config = config;
        this.board = board;
        this.random = new Random(seed);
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

        // результат хода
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

    // Спавнит случайную плитку в одной из свободных клеток по правилам spawnRules.
    public boolean spawnTile() {
        List<Position> emptyPositions = board.getEmptyPositions();
        if (emptyPositions.isEmpty()) {
            return false;
        }

        Position chosenPosition = emptyPositions.get(random.nextInt(emptyPositions.size()));
        Tile tileToSpawn = rollTile();
        board.setTile(chosenPosition.row(), chosenPosition.col(), tileToSpawn);
        return true;
    }

    private void initializeInitialBoard() {
        for (int i = 0; i < INITIAL_TILES_COUNT; i++) {
            spawnTile();
        }
    }

    // Выбирает плитку на основе дискретного распределения вероятностей БЕЗ использования double.
    private Tile rollTile() {
        List<SpawnRule> rules = config.spawnRules();
        if (rules == null || rules.isEmpty()) {
            throw new IllegalStateException("Список spawnRules пуст");
        }

        // Находим максимальное количество знаков после запятой среди всех вероятностей
        int maxScale = 0;
        for (SpawnRule rule : rules) {
            BigDecimal prob = rule.probability();
            if (prob != null && prob.scale() > maxScale) {
                maxScale = prob.scale();
            }
        }

        // Переводим вероятности в целые числа
        BigDecimal multiplier = BigDecimal.TEN.pow(maxScale);
        int totalWeight = multiplier.intValueExact();
        int roll = random.nextInt(totalWeight);

        // выбор правила
        int accumulated = 0;
        for (SpawnRule rule : rules) {
            BigDecimal prob = rule.probability();
            if (prob == null) {
                continue;
            }
            int ruleWeight = prob.multiply(multiplier).intValueExact();
            accumulated += ruleWeight;
            if (roll < accumulated) {
                String cashbackStr = rule.cashback();
                int cashbackValue = cashbackStr != null ? Integer.parseInt(cashbackStr) : 1;
                return new Tile(cashbackValue);
            }
        }

        // Защитная ветка: fallback на первую плитку
        String fallbackStr = rules.getFirst().cashback();
        return new Tile(fallbackStr != null ? Integer.parseInt(fallbackStr) : 1);
    }

    public int getScore() {
        return score;
    }
}
