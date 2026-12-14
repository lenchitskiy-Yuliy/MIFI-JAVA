package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Queue;
import java.util.stream.Collectors;

public final class SimulateBattleImpl implements SimulateBattle {
  private static final Comparator<Unit> INITIATIVE =
      Comparator.comparingInt(Unit::getBaseAttack).reversed();

  // GameScreen ищет это поле по имени.
  private PrintBattleLog printBattleLog;

  public SimulateBattleImpl() {}

  SimulateBattleImpl(PrintBattleLog printBattleLog) {
    this.printBattleLog = printBattleLog;
  }

  @Override
  public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
    while (true) {
      RoundSide player = new RoundSide(playerArmy);
      RoundSide computer = new RoundSide(computerArmy);
      boolean attacked = false;

      while (!player.turns.isEmpty() || !computer.turns.isEmpty()) {
        attacked |= takeTurn(player, computer);
        attacked |= takeTurn(computer, player);
        if (player.alive == 0 || computer.alive == 0) {
          return;
        }
      }

      if (!attacked) {
        return;
      }
    }
  }

  private boolean takeTurn(RoundSide allies, RoundSide enemies) throws InterruptedException {
    Unit unit = allies.next();
    if (unit == null || enemies.alive == 0) {
      return false;
    }

    Unit target = unit.getProgram().attack();
    if (printBattleLog != null) {
      printBattleLog.printBattleLog(unit, target);
    }
    if (!unit.isAlive()) {
      allies.alive--;
    }
    if (target != null && !target.isAlive()) {
      enemies.alive--;
    }
    return target != null;
  }

  private static final class RoundSide {
    private final Queue<Unit> turns;
    private int alive;

    private RoundSide(Army army) {
      turns =
          army.getUnits().stream()
              .filter(Unit::isAlive)
              .sorted(INITIATIVE)
              .collect(Collectors.toCollection(ArrayDeque::new));
      alive = turns.size();
    }

    private Unit next() {
      while (!turns.isEmpty()) {
        Unit unit = turns.remove();
        if (unit.isAlive()) {
          return unit;
        }
      }
      return null;
    }
  }
}
