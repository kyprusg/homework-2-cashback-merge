package academy.cashbackmerge;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

// CLI подкоманда для запуска симуляции кампании.
@Command(
        name = "simulate",
        description = "Запуск симуляции кампании и генерация отчёта",
        mixinStandardHelpOptions = true)
public final class SimulateCommand implements Callable<Integer> {

    private static final int DEFAULT_PLAYERS = 10_000;
    private static final long DEFAULT_SEED = 42L;

    @Option(
            names = {"--config"},
            required = true,
            description = "Путь к JSON-файлу конфига кампании")
    private @Nullable Path configPath;

    @Option(
            names = {"--players"},
            defaultValue = "10000",
            description = "Число игроков для симуляции")
    private int players = DEFAULT_PLAYERS;

    @Option(
            names = {"--strategy"},
            defaultValue = "random",
            description = "Стратегия игрока (например, random)")
    private String strategy = "random";

    @Option(
            names = {"--seed"},
            defaultValue = "42",
            description = "Зерно псевдослучайных чисел")
    private long seed = DEFAULT_SEED;

    @Option(
            names = {"--output"},
            description = "Путь для сохранения отчёта (Markdown)")
    private @Nullable Path outputPath;

    @Override
    public Integer call() throws IOException {
        if (configPath == null) {
            throw new IllegalArgumentException("Параметр --config обязателен для запуска симуляции");
        }

        CampaignConfig config = ConfigLoader.load(configPath);
        Simulator simulator = new Simulator();
        SimulationReport report = simulator.simulate(config, players, strategy, seed);

        String markdown = report.toMarkdown();
        if (outputPath != null) {
            Files.writeString(outputPath, markdown);
        } else {
            System.out.println(markdown);
        }
        return 0;
    }
}
