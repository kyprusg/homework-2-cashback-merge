package academy.cashbackmerge;

import java.util.Comparator;
import java.util.List;

// Калькулятор наград на основе максимальной плитки, собранной игроком.
public final class RewardCalculator {

    private RewardCalculator() {
        // Утилитный класс
    }

    public static int calculateReward(CampaignConfig config, int maxTileValue) {
        List<RewardRule> table = config.rewardTable();
        if (table == null || table.isEmpty()) {
            return 0;
        }

        // Сортируем правила по возрастанию номинала кэшбэка
        List<RewardRule> sortedRules = table.stream()
                .filter(r -> r.cashback() != null && r.reward() != null)
                .sorted(Comparator.comparingInt(r -> Integer.parseInt(r.cashback())))
                .toList();

        int reward = 0;
        for (RewardRule rule : sortedRules) {
            int tier = Integer.parseInt(rule.cashback());
            if (maxTileValue >= tier) {
                reward = Integer.parseInt(rule.reward());
            }
        }
        return reward;
    }
}
