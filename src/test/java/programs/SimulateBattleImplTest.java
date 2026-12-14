package programs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import com.battle.heroes.army.programs.computer.ComputerKnightProgram;
import com.battle.heroes.army.programs.user.UserArcherProgram;
import com.battle.heroes.util.GameSpeedUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(5)
class SimulateBattleImplTest {
  private final List<Unit> turns = new ArrayList<>();
  private final SimulateBattleImpl battle =
      new SimulateBattleImpl((unit, target) -> turns.add(unit));

  @Test
  void skipsDeadBeforeTheirTurnAndFinishesUnequalRound() throws InterruptedException {
    Unit strong = Units.at(24, 0);
    Unit weak = Units.at(25, 0);
    weak.setBaseAttack(1);
    Unit first = Units.at(2, 0);
    Unit second = Units.at(2, 1);
    second.setBaseAttack(2);
    act(strong, () -> kill(first));
    act(second, () -> null);
    act(weak, () -> kill(second));

    battle.simulate(new Army(List.of(weak, strong)), new Army(List.of(second, first)));
    assertEquals(List.of(strong, second, weak), turns);
  }

  @Test
  void playsSeveralRoundsWithLibraryPrograms() throws InterruptedException {
    Unit archer = Units.at(24, 0);
    Unit knight = Units.at(2, 0);
    Army player = new Army(List.of(archer));
    Army computer = new Army(List.of(knight));
    GameSpeedUtil speed = new GameSpeedUtil(0);
    archer.setHealth(10);
    archer.setBaseAttack(2);
    archer.setProgram(new UserArcherProgram(archer, player, computer, speed));
    knight.setProgram(
        new ComputerKnightProgram(
            knight,
            computer,
            player,
            speed,
            new SuitableForAttackUnitsFinderImpl(),
            new UnitTargetPathFinderImpl()));

    battle.simulate(player, computer);
    assertEquals(List.of(archer, knight, archer, knight), turns);
    assertFalse(archer.isAlive());
    assertEquals(26, knight.getHealth());
    assertEquals(2, knight.getxCoordinate());
  }

  @Test
  void stopsWhenBothUnitsDie() throws InterruptedException {
    Unit attacker = Units.at(24, 0);
    Unit target = Units.at(2, 0);
    act(
        attacker,
        () -> {
          kill(attacker);
          return kill(target);
        });
    battle.simulate(new Army(List.of(attacker)), new Army(List.of(target)));
    assertEquals(List.of(attacker), turns);
  }

  @Test
  void logsMissesAndStopsAfterRoundWithoutTargets() throws InterruptedException {
    Unit player = Units.at(24, 0);
    Unit computer = Units.at(2, 0);
    act(player, () -> null);
    act(computer, () -> null);
    battle.simulate(new Army(List.of(player)), new Army(List.of(computer)));
    assertEquals(List.of(player, computer), turns);
  }

  @Test
  void doesNotAttackEmptyArmy() throws InterruptedException {
    battle.simulate(new Army(List.of(Units.at(24, 0))), new Army());
    assertTrue(turns.isEmpty());
  }

  @Test
  void propagatesInterruption() {
    Unit player = Units.at(24, 0);
    player.setProgram(
        new Program(player, null, null, null) {
          @Override
          public Unit attack() throws InterruptedException {
            throw new InterruptedException();
          }
        });
    assertThrows(
        InterruptedException.class,
        () -> battle.simulate(new Army(List.of(player)), new Army(List.of(Units.at(2, 0)))));
  }

  @Test
  void processesLargeQueuesOncePerRound() throws InterruptedException {
    Army player = new Army();
    Army computer = new Army();
    int armySize = 10_000;
    for (int i = 0; i < armySize; i++) {
      Unit attacker = Units.at(24, 0);
      Unit target = Units.at(2, 0);
      act(attacker, () -> kill(target));
      act(target, () -> null);
      player.getUnits().add(attacker);
      computer.getUnits().add(target);
    }
    battle.simulate(player, computer);
    assertEquals(2 * armySize - 1, turns.size());
  }

  private Unit kill(Unit unit) {
    unit.setAlive(false);
    return unit;
  }

  private void act(Unit attacker, Supplier<Unit> action) {
    attacker.setProgram(
        new Program(attacker, null, null, null) {
          @Override
          public Unit attack() {
            return action.get();
          }
        });
  }
}
