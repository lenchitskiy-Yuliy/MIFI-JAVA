package programs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.battle.heroes.army.Unit;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SuitableForAttackUnitsFinderImplTest {
  private final SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void onlyAdjacentLivingUnitsGiveCover(boolean left) {
    int back = left ? 0 : 26;
    int middle = left ? 1 : 25;
    int front = left ? 2 : 24;
    Unit exposed = Units.at(back, 0);
    Unit dead = Units.at(middle, 0);
    dead.setAlive(false);
    Unit first = Units.at(front, 0);
    Unit second = Units.at(front, 20);
    List<Unit> rear = List.of(exposed, Units.at(back, 20));
    List<Unit> center = List.of(dead, Units.at(middle, 20));
    List<Unit> forward = List.of(first, second);

    var rows = left ? List.of(rear, center, forward) : List.of(forward, center, rear);
    assertEquals(
        left ? List.of(exposed, first, second) : List.of(first, second, exposed),
        finder.getSuitableUnits(rows, left));
  }

  @Test
  void ignoresEmptyRowsAndDeadUnits() {
    Unit dead = Units.at(1, 2);
    dead.setAlive(false);
    assertTrue(
        finder.getSuitableUnits(List.of(List.of(), List.of(dead), List.of()), true).isEmpty());
  }
}
