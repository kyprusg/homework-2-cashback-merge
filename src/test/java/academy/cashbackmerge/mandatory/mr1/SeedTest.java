package academy.cashbackmerge.mandatory.mr1;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import academy.cashbackmerge.CampaignConfig;
import academy.cashbackmerge.ConfigLoader;
import academy.cashbackmerge.GameSession;
import academy.cashbackmerge.SimulationReport;
import academy.cashbackmerge.Simulator;
import java.io.IOException;
import java.nio.file.Path;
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
    @DisplayName("Одинаковый конфиг, seed и стратегия дают одинаковый отчёт симуляции")
    void sameInputsProduceSameSimulationReport() throws IOException {
        Path configPath = Path.of("config/campaign.example.json");
        CampaignConfig config = ConfigLoader.load(configPath);
        Simulator simulator = new Simulator();

        SimulationReport report1 = simulator.simulate(config, 50, "random", 777L);
        SimulationReport report2 = simulator.simulate(config, 50, "random", 777L);

        // Идентичные входные данные гарантируют побитово одинаковый результат симуляции
        assertThat(report1).isEqualTo(report2);
        assertThat(report1.toMarkdown()).isEqualTo(report2.toMarkdown());
    }
}
