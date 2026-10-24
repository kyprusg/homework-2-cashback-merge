package academy.cashbackmerge;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

/** Точка входа в Cashback Merge. */
@CommandLine.Command(
        name = "cashback-merge",
        subcommands = {SimulateCommand.class},
        mixinStandardHelpOptions = true,
        description = "Cashback Merge — симулятор мини-игры 2048 с кэшбэком.")
public final class Main implements Runnable {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    @Override
    public void run() {
        System.out.println("Cashback Merge — используй подкоманду 'simulate' для запуска симуляции.");
    }

    private Main() {}

    public static void main(String[] args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));

        int exitCode = new CommandLine(new Main()).execute(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}
