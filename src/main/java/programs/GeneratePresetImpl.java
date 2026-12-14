package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;
import domain.Battlefield;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

public final class GeneratePresetImpl implements GeneratePreset {
  private static final int TYPE_LIMIT = 11;
  private static final int CAPACITY = Battlefield.ARMY_DEPTH * Battlefield.HEIGHT;
  private static final Comparator<Unit> PRIORITY =
      Comparator.comparingDouble((Unit unit) -> (double) unit.getBaseAttack() / unit.getCost())
          .thenComparingDouble(unit -> (double) unit.getHealth() / unit.getCost())
          .thenComparingInt(Unit::getBaseAttack)
          .reversed();

  @Override
  public Army generate(List<Unit> unitList, int maxPoints) {
    if (maxPoints <= 0) {
      return new Army();
    }

    List<Unit> types =
        unitList.stream().filter(unit -> unit.getCost() > 0).sorted(PRIORITY).toList();
    List<Unit> units = new ArrayList<>();
    int points = 0;

    for (Unit type : types) {
      int affordable = (maxPoints - points) / type.getCost();
      int freeCells = CAPACITY - units.size();
      int count = Math.min(TYPE_LIMIT, Math.min(affordable, freeCells));
      for (int i = 1; i <= count; i++) {
        units.add(createUnit(type, i, units.size()));
      }
      points += count * type.getCost();
      if (points == maxPoints || units.size() == CAPACITY) {
        break;
      }
    }

    Army army = new Army(units);
    army.setPoints(points);
    return army;
  }

  private Unit createUnit(Unit type, int number, int position) {
    int x = Battlefield.ARMY_DEPTH - 1 - position / Battlefield.HEIGHT;
    int y = position % Battlefield.HEIGHT;
    return new Unit(
        type.getUnitType() + " " + number,
        type.getUnitType(),
        type.getHealth(),
        type.getBaseAttack(),
        type.getCost(),
        type.getAttackType(),
        new HashMap<>(type.getAttackBonuses()),
        new HashMap<>(type.getDefenceBonuses()),
        x,
        y);
  }
}
