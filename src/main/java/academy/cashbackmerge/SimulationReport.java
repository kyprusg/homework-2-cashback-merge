package academy.cashbackmerge;

import java.math.BigDecimal;
import java.util.Map;

// Результат симуляции кампании.
public record SimulationReport(
        int totalPlayers,
        int movesLimit,
        long seed,
        String strategy,
        Map<Integer, Integer> tileDistribution,
        Map<Integer, Integer> rewardDistribution,
        BigDecimal averageScore,
        int maxScore,
        BigDecimal actualMaxRewardRate,
        BigDecimal maxRewardAllowedRate,
        SimulationStatus status) {

    // Формирует человекочитаемый отчёт в формате Markdown.
    public String toMarkdown() {
        StringBuilder sb = new StringBuilder();
        sb.append("# Отчёт симуляции Cashback Merge")
                .append(System.lineSeparator())
                .append(System.lineSeparator());

        sb.append("## Параметры симуляции").append(System.lineSeparator());
        sb.append("- Число игроков: ").append(totalPlayers).append(System.lineSeparator());
        sb.append("- Лимит ходов: ").append(movesLimit).append(System.lineSeparator());
        sb.append("- Seed: ").append(seed).append(System.lineSeparator());
        sb.append("- Стратегия: ")
                .append(strategy)
                .append(System.lineSeparator())
                .append(System.lineSeparator());

        sb.append("## Метрики и экономика").append(System.lineSeparator());
        sb.append("- Средний score: ").append(averageScore).append(System.lineSeparator());
        sb.append("- Максимальный score: ").append(maxScore).append(System.lineSeparator());
        sb.append("- Доля максимальной награды: ").append(actualMaxRewardRate).append(System.lineSeparator());
        sb.append("- Допустимая доля: ").append(maxRewardAllowedRate).append(System.lineSeparator());
        sb.append("- Статус бизнес-ограничения: ")
                .append(status)
                .append(System.lineSeparator())
                .append(System.lineSeparator());

        sb.append("## Распределение плиток").append(System.lineSeparator());
        sb.append("| Номинал плитки | Количество игроков |").append(System.lineSeparator());
        sb.append("| :--- | :--- |").append(System.lineSeparator());
        tileDistribution.forEach((tile, count) -> sb.append(String.format("| %d%% | %d |%n", tile, count)));
        sb.append(System.lineSeparator());

        sb.append("## Распределение наград").append(System.lineSeparator());
        sb.append("| Размер награды | Количество игроков |").append(System.lineSeparator());
        sb.append("| :--- | :--- |").append(System.lineSeparator());
        rewardDistribution.forEach((reward, count) -> sb.append(String.format("| %d | %d |%n", reward, count)));

        return sb.toString();
    }
}
