package academy.cashbackmerge;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

// Сервис взвешенного случайного выбора плитки
public final class TileSpawner {

    private final List<SpawnRule> rules;
    private final BigDecimal multiplier;
    private final int totalWeight;

    public TileSpawner(CampaignConfig config) {
        List<SpawnRule> spawnRules = config.spawnRules();
        if (spawnRules == null || spawnRules.isEmpty()) {
            throw new IllegalArgumentException("Список spawnRules не может быть пустым");
        }
        this.rules = spawnRules;

        // Находим максимальный масштаб точности (scale) среди всех вероятностей
        int maxScale = 0;
        for (SpawnRule rule : rules) {
            BigDecimal prob = rule.probability();
            if (prob != null && prob.scale() > maxScale) {
                maxScale = prob.scale();
            }
        }

        // Множитель для перевода десятичных дробей в целые веса
        this.multiplier = BigDecimal.TEN.pow(maxScale);
        this.totalWeight = this.multiplier.intValueExact();
    }

    // Выбирает плитку на основе дискретного распределения вероятностей.
    public Tile rollTile(Random random) {
        int roll = random.nextInt(totalWeight);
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

        String fallbackStr = rules.get(0).cashback();
        return new Tile(fallbackStr != null ? Integer.parseInt(fallbackStr) : 1);
    }
}
