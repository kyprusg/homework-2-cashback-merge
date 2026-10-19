package academy.cashbackmerge;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

//Описание правила появления новой плитки.
//@param cashback номинал кэшбэка на плитке (например, "1" или "2")
//@param probability вероятность появления плитки (в диапазоне от 0 до 1)
@JsonIgnoreProperties(ignoreUnknown = true)
public record SpawnRule(
    @Nullable String cashback,
    @Nullable BigDecimal probability
){}
