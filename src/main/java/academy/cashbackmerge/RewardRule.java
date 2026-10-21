package academy.cashbackmerge;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.jspecify.annotations.Nullable;

// Строка таблицы наград за собранный кэшбэк.
// cashback номинал кэшбэка
// reward размер вознаграждения
@JsonIgnoreProperties(ignoreUnknown = true)
public record RewardRule(
        @Nullable String cashback, @Nullable String reward) {}
