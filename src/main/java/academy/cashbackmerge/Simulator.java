package academy.cashbackmerge;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

// Движок пакетной симуляции тысяч сессий игроков
public final class Simulator {

    private static final int DEFAULT_MAX_CASHBACK = 32;
    private static final int RATE_SCALE = 4;
    private static final int SCORE_SCALE = 2;

    // Запускает симуляцию для заданного числа игроков и формирует отчёт
    public SimulationReport simulate(CampaignConfig config, int playersCount, String strategyName, long seed) {
        if (playersCount <= 0) {
            throw new IllegalArgumentException("Число игроков должно быть > 0: " + playersCount);
        }

        PlayerStrategy strategy = resolveStrategy(strategyName);
        Random masterRandom = new Random(seed);

        Map<Integer, Integer> tileDistribution = new TreeMap<>();
        Map<Integer, Integer> rewardDistribution = new TreeMap<>();

        long totalScoreSum = 0;
        int maxScore = 0;
        int maxRewardWinnersCount = 0;

        int targetMaxCashback = config.maxRewardCashback() != null
                ? Integer.parseInt(config.maxRewardCashback())
                : DEFAULT_MAX_CASHBACK;

        for (int i = 0; i < playersCount; i++) {
            long playerSeed = masterRandom.nextLong();
            GameSession session = new GameSession(config, playerSeed);
            Random playerMoveRandom = new Random(playerSeed);

            while (!session.isGameOver()) {
                boolean moved = strategy.makeMove(session, playerMoveRandom);
                if (!moved) {
                    break;
                }
            }

            int finalMaxTile = session.getBoard().getMaxTileValue();
            int finalReward = RewardCalculator.calculateReward(config, finalMaxTile);
            int finalScore = session.getScore();

            tileDistribution.merge(finalMaxTile, 1, Integer::sum);
            rewardDistribution.merge(finalReward, 1, Integer::sum);

            totalScoreSum += finalScore;
            if (finalScore > maxScore) {
                maxScore = finalScore;
            }

            if (finalMaxTile >= targetMaxCashback) {
                maxRewardWinnersCount++;
            }
        }

        BigDecimal averageScore = BigDecimal.valueOf(totalScoreSum)
                .divide(BigDecimal.valueOf(playersCount), SCORE_SCALE, RoundingMode.HALF_UP);

        BigDecimal actualMaxRewardRate = BigDecimal.valueOf(maxRewardWinnersCount)
                .divide(BigDecimal.valueOf(playersCount), RATE_SCALE, RoundingMode.HALF_UP);

        BigDecimal allowedRate = config.maxRewardAllowedRate() != null ? config.maxRewardAllowedRate() : BigDecimal.ONE;

        SimulationStatus status =
                actualMaxRewardRate.compareTo(allowedRate) <= 0 ? SimulationStatus.OK : SimulationStatus.FAILED;

        return new SimulationReport(
                playersCount,
                config.movesLimit(),
                seed,
                strategyName,
                tileDistribution,
                rewardDistribution,
                averageScore,
                maxScore,
                actualMaxRewardRate,
                allowedRate,
                status);
    }

    private PlayerStrategy resolveStrategy(String strategyName) {
        if ("random".equalsIgnoreCase(strategyName)) {
            return new RandomStrategy();
        }
        throw new IllegalArgumentException("Неизвестная стратегия: " + strategyName);
    }
}
