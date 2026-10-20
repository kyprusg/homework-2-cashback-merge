package academy.cashbackmerge.mandatory.mr1;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.fail;

import academy.cashbackmerge.CampaignConfig;
import academy.cashbackmerge.ConfigLoader;
import academy.cashbackmerge.GameSession;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: воспроизводимость по seed. */
@DisplayName("MR1. Воспроизводимость по seed")
class SeedTest {

    @Test
    @DisplayName("Одинаковый конфиг и seed дают одинаковое начальное поле")
    void sameConfigAndSeedProduceSameInitialBoard() throws IOException {
        Path configPath = Path.of("config/campaign.example.json");
        CampaignConfig config = ConfigLoader.load(configPath);
        long seed = 42L;

        GameSession session1 = new GameSession(config, seed);
        GameSession session2 = new GameSession(config, seed);

        // Поля двух сессий с одинаковым seed должны быть поклеточно идентичны
        assertThat(session1.getBoard()).isEqualTo(session2.getBoard());
        assertThat(session1.getMovesRemaining()).isEqualTo(config.movesLimit());

        // Разный seed должен создавать независимые состояния
        long differentSeed = 9999L;
        GameSession session3 = new GameSession(config, differentSeed);
        assertThat(session1.getBoard()).isNotEqualTo(session3.getBoard());
    }

    @Test
    @Disabled("MR3: реализуй тест и удали эту строку")
    @DisplayName("Одинаковый конфиг, seed и стратегия дают одинаковый отчёт симуляции")
    void sameInputsProduceSameSimulationReport() {
        fail("Тест не реализован");
    }
}
