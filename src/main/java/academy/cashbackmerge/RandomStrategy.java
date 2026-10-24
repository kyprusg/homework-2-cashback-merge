package academy.cashbackmerge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Стратегия случайных ходов. Перебирает направления в случайном порядке, пока не найдет валидный ход.
public final class RandomStrategy implements PlayerStrategy {

    @Override
    public boolean makeMove(GameSession session, Random random) {
        List<Direction> directions = new ArrayList<>(List.of(Direction.values()));
        Collections.shuffle(directions, random);

        for (Direction direction : directions) {
            MoveResult result = session.applyMove(direction);
            if (result.valid()) {
                return true;
            }
        }
        return false;
    }
}
