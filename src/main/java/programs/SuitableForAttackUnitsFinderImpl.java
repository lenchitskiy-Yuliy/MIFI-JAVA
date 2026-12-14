package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;
import domain.Battlefield;
import java.util.ArrayList;
import java.util.List;

public final class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
  @Override
  public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
    boolean[][] occupied = new boolean[Battlefield.WIDTH][Battlefield.HEIGHT];
    List<Unit> targets = new ArrayList<>();
    for (List<Unit> row : unitsByRow) {
      for (Unit unit : row) {
        if (unit != null && unit.isAlive()) {
          occupied[unit.getxCoordinate()][unit.getyCoordinate()] = true;
          targets.add(unit);
        }
      }
    }

    int direction = isLeftArmyTarget ? 1 : -1;
    targets.removeIf(
        unit -> {
          int x = unit.getxCoordinate() + direction;
          int y = unit.getyCoordinate();
          return Battlefield.contains(x, y) && occupied[x][y];
        });
    return targets;
  }
}
