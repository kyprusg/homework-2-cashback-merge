package academy.cashbackmerge;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

//класс для чтения и валидации конфигурации кампании.

public final class ConfigLoader {

    private static final int MIN_MOVES_LIMIT = 1;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private ConfigLoader() {
        // Защита от создания экземпляров утилитного класса
    }

    //Загружает конфигурацию из файла по указанному пути и валидирует её.
    public static CampaignConfig load(Path path) throws IOException {
        CampaignConfig config = OBJECT_MAPPER.readValue(path.toFile(), CampaignConfig.class);
        validate(config);
        return config;
    }

    //Загружает конфигурацию из File и валидирует её.
    public static CampaignConfig load(File file) throws IOException {
        CampaignConfig config = OBJECT_MAPPER.readValue(file, CampaignConfig.class);
        validate(config);
        return config;
    }

    //Парсит конфигурацию из строки JSON и валидирует её.
    public static CampaignConfig fromJson(String json) throws IOException {
        CampaignConfig config = OBJECT_MAPPER.readValue(json, CampaignConfig.class);
        validate(config);
        return config;
    }

    //Проверяет обязательные инварианты конфигурации.
    public static void validate(CampaignConfig config) {
        //movesLimit > 0
        if (config.movesLimit() < MIN_MOVES_LIMIT) {
            throw new IllegalArgumentException(
                "movesLimit должен быть строго больше 0, получено: " + config.movesLimit()
            );
        }

        //spawnRules не null и не пустой
        List<SpawnRule> rules = config.spawnRules();
        if (rules == null || rules.isEmpty()) {
            throw new IllegalArgumentException("Список spawnRules не может быть пустым или отсутствовать");
        }

        //вероятности корректны и в сумме дают строго 1
        BigDecimal sumProbability = BigDecimal.ZERO;
        for (SpawnRule rule : rules) {
            BigDecimal probability = rule.probability();
            if (probability == null) {
                throw new IllegalArgumentException("Вероятность в spawnRule не может быть null");
            }
            if (probability.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                    "Вероятность должна быть строго положительной, получено: " + probability
                );
            }
            sumProbability = sumProbability.add(probability);
        }

        // ВАЖНО: BigDecimal.compareTo вместо equals!
        // equals() сравнивает значения с учетом масштаба (1.00 != 1.0).
        // compareTo() сравнивает только математическое значение (1.00 == 1).
        if (sumProbability.compareTo(BigDecimal.ONE) != 0) {
            throw new IllegalArgumentException(
                "Сумма вероятностей spawnRules должна быть строго равна 1, получено: " + sumProbability
            );
        }
    }
}
