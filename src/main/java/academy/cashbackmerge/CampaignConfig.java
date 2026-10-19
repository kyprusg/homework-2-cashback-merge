package academy.cashbackmerge;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;
import org.jspecify.annotations.Nullable;

// Полная конфигурация кампании игры Cashback Merge.
@JsonIgnoreProperties(ignoreUnknown = true)
public record CampaignConfig(
        int boardSize,
        int movesLimit,
        @Nullable List<SpawnRule> spawnRules,
        @Nullable List<RewardRule> rewardTable,
        @Nullable String maxRewardCashback,
        @Nullable BigDecimal maxRewardAllowedRate) {}
