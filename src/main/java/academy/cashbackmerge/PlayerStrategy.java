package academy.cashbackmerge;

import java.util.Random;

// стратегия принятия решений игроком
public interface PlayerStrategy {
    boolean makeMove(GameSession session, Random random);
}
