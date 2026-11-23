package academy.cashbackmerge.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.cashbackmerge.CampaignConfig;
import academy.cashbackmerge.ConfigLoader;
import academy.cashbackmerge.SpawnRule;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Обязательные тесты: конфиг кампании. */
@DisplayName("MR1. Конфиг кампании")
class ConfigValidationTest {

    @Test
    @DisplayName("Валидный конфиг принимается")
    void validConfigIsAccepted() throws IOException {
        Path examplePath = Path.of("config/campaign.example.json");
        CampaignConfig config = ConfigLoader.load(examplePath);

        assertThat(config).isNotNull();
        assertThat(config.movesLimit()).isPositive();
        assertThat(config.spawnRules()).isNotNull().isNotEmpty();
    }

    @Test
    @DisplayName("Сумма вероятностей spawn-правил не равна 1 — конфиг отклоняется")
    void probabilitiesNotSummingToOneAreRejected() {
        CampaignConfig invalidConfig = new CampaignConfig(
                4,
                100,
                List.of(new SpawnRule("1", new BigDecimal("0.80")), new SpawnRule("2", new BigDecimal("0.10"))),
                null,
                "32",
                new BigDecimal("0.20"));

        assertThatThrownBy(() -> ConfigLoader.validate(invalidConfig))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Сумма вероятностей");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("movesLimit <= 0 — конфиг отклоняется")
    void nonPositiveMovesLimitIsRejected(int movesLimit) {
        CampaignConfig invalidConfig = new CampaignConfig(
                4, movesLimit, List.of(new SpawnRule("1", BigDecimal.ONE)), null, "32", new BigDecimal("0.20"));

        assertThatThrownBy(() -> ConfigLoader.validate(invalidConfig))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("movesLimit");
    }

    @Test
    @DisplayName("Пустой список spawn-правил — конфиг отклоняется")
    void emptySpawnRulesAreRejected() {
        CampaignConfig invalidConfig =
                new CampaignConfig(4, 50, Collections.emptyList(), null, "32", new BigDecimal("0.20"));

        assertThatThrownBy(() -> ConfigLoader.validate(invalidConfig))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("spawnRules");
    }
}
