package academy.cashbackmerge.mandatory.mr3;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import academy.cashbackmerge.CampaignConfig;
import academy.cashbackmerge.ConfigLoader;
import academy.cashbackmerge.RewardCalculator;
import academy.cashbackmerge.SimulationReport;
import academy.cashbackmerge.SimulationStatus;
import academy.cashbackmerge.Simulator;
import academy.cashbackmerge.Tile;
import academy.cashbackmerge.TileSpawner;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: награды, симуляция и отчёт. */
@DisplayName("MR3. Награды и симуляция")
class RewardAndSimulationTest {

    private static final Path CONFIG_PATH = Path.of("config/campaign.example.json");

    @Test
    @DisplayName("Максимальная плитка 16% даёт награду соответствующего tier")
    void rewardMatchesHighestTile() throws IOException {
        CampaignConfig config = ConfigLoader.load(CONFIG_PATH);

        int reward16 = RewardCalculator.calculateReward(config, 16);
        assertThat(reward16).isEqualTo(500);

        int reward32 = RewardCalculator.calculateReward(config, 32);
        assertThat(reward32).isEqualTo(2000);

        int reward2 = RewardCalculator.calculateReward(config, 2);
        assertThat(reward2).isZero();
    }

    @Test
    @DisplayName("Weighted random учитывает вероятности из конфига")
    void spawnRespectsConfiguredProbabilities() throws IOException {
        CampaignConfig config = ConfigLoader.load(CONFIG_PATH);
        TileSpawner spawner = new TileSpawner(config);
        Random random = new Random(42L);

        int totalRolls = 10_000;
        int count1 = 0;
        int count2 = 0;

        for (int i = 0; i < totalRolls; i++) {
            Tile tile = spawner.rollTile(random);
            if (tile.value() == 1) {
                count1++;
            } else if (tile.value() == 2) {
                count2++;
            }
        }

        // В конфиге 85% для 1 и 15% для 2. Проверяем попадание в узкий доверительный интервал
        assertThat(count1).isBetween(8300, 8700);
        assertThat(count2).isBetween(1300, 1700);
    }

    @Test
    @DisplayName("Отчёт содержит распределение максимальных плиток и наград")
    void reportContainsDistributions() throws IOException {
        CampaignConfig config = ConfigLoader.load(CONFIG_PATH);
        Simulator simulator = new Simulator();

        SimulationReport report = simulator.simulate(config, 100, "random", 42L);

        assertThat(report.tileDistribution().isEmpty()).isFalse();
        assertThat(report.rewardDistribution().isEmpty()).isFalse();

        String markdown = report.toMarkdown();
        assertThat(markdown).contains("Распределение плиток");
        assertThat(markdown).contains("Распределение наград");
    }

    @Test
    @DisplayName("Отчёт содержит долю игроков с максимальной наградой")
    void reportContainsMaxRewardRate() throws IOException {
        CampaignConfig config = ConfigLoader.load(CONFIG_PATH);
        Simulator simulator = new Simulator();

        SimulationReport report = simulator.simulate(config, 100, "random", 42L);

        assertThat(report.actualMaxRewardRate()).isNotNull().isBetween(BigDecimal.ZERO, BigDecimal.ONE);
        assertThat(report.toMarkdown()).contains("Доля максимальной награды");
    }

    @Test
    @DisplayName("Статус OK, если actualMaxRewardRate <= maxRewardAllowedRate, иначе FAILED")
    void reportStatusReflectsBusinessConstraint() throws IOException {
        CampaignConfig config = ConfigLoader.load(CONFIG_PATH);
        Simulator simulator = new Simulator();

        // 1. Стандартная симуляция
        SimulationReport report = simulator.simulate(config, 100, "random", 42L);
        if (report.actualMaxRewardRate().compareTo(report.maxRewardAllowedRate()) <= 0) {
            assertThat(report.status()).isEqualTo(SimulationStatus.OK);
        } else {
            assertThat(report.status()).isEqualTo(SimulationStatus.FAILED);
        }

        // 2. Искусственный строгий конфиг с лимитом 0.00, гарантирующий статус FAILED
        CampaignConfig strictConfig = new CampaignConfig(
                config.boardSize(),
                config.movesLimit(),
                config.spawnRules(),
                config.rewardTable(),
                "1", // Даже плитка 1% считается победной
                BigDecimal.ZERO // Разрешено 0%
                );
        SimulationReport failedReport = simulator.simulate(strictConfig, 20, "random", 42L);
        assertThat(failedReport.status()).isEqualTo(SimulationStatus.FAILED);
    }
}
