package programs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class GeneratePresetImplTest {
  private final GeneratePresetImpl generator = new GeneratePresetImpl();

  @Test
  void fillsBudgetWithoutOverlappingUnits() {
    List<Unit> types =
        List.of(
            type("Archer", 10, 2, 20),
            type("Knight", 30, 5, 50),
            type("Swordsman", 20, 4, 40),
            type("Pikeman", 15, 3, 30));
    Army army = generator.generate(types, 1500);
    List<Unit> units = army.getUnits();

    assertEquals(1500, army.getPoints());
    assertEquals(army.getPoints(), units.stream().mapToInt(Unit::getCost).sum());
    assertEquals(
        Map.of("Archer", 9L, "Knight", 11L, "Swordsman", 11L, "Pikeman", 11L),
        units.stream().collect(Collectors.groupingBy(Unit::getUnitType, Collectors.counting())));
    Set<String> names = new HashSet<>();
    Set<List<Integer>> positions = new HashSet<>();
    for (Unit unit : units) {
      int x = unit.getxCoordinate();
      int y = unit.getyCoordinate();
      assertTrue(unit.isAlive());
      assertTrue(x >= 0 && x <= 2);
      assertTrue(y >= 0 && y < 21);
      assertTrue(names.add(unit.getName()), unit.getName());
      assertTrue(positions.add(List.of(x, y)), x + ", " + y);
    }
  }

  @Test
  void ranksAttackBeforeHealthAndUsesRemainingPoints() {
    Unit cheap = type("Cheap", 90, 1, 5);
    Unit strong = type("Strong", 10, 6, 10);
    Unit sturdy = type("Sturdy", 24, 12, 20);
    Army army = generator.generate(List.of(cheap, strong, sturdy), 25);

    assertEquals(
        List.of("Sturdy", "Cheap"), army.getUnits().stream().map(Unit::getUnitType).toList());
    Unit first = army.getUnits().get(0);
    assertNotSame(sturdy, first);
    assertEquals(sturdy.getAttackBonuses(), first.getAttackBonuses());
    assertNotSame(sturdy.getAttackBonuses(), first.getAttackBonuses());
    assertEquals(25, army.getPoints());
  }

  @Test
  void returnsEmptyArmyWhenNothingFits() {
    assertTrue(generator.generate(List.of(), 100).getUnits().isEmpty());
    assertTrue(generator.generate(List.of(Units.at(0, 0)), 0).getUnits().isEmpty());
    assertTrue(generator.generate(List.of(Units.at(0, 0)), 49).getUnits().isEmpty());
  }

  private Unit type(String name, int health, int attack, int cost) {
    return new Unit(
        name, name, health, attack, cost, "Close combat", Map.of("Knight", 1.5), Map.of(), 0, 0);
  }
}
