package academy.cashbackmerge;

public record MoveResult(
        boolean valid, // валидность(произошел ли сдвиг или слияние)
        int scoreGained, // очки начисленные за слияние на этом ходу
        int totalScore, // общий счет игры после хода
        int movesRemaining, // оставшееся количество ходов
        boolean gameOver // завершена ли игра
        ) {}
