package programs;

import com.battle.heroes.army.Unit;
import java.util.Map;

final class Units {
  private Units() {}

  static Unit at(int x, int y) {
    return new Unit("Knight", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), x, y);
  }
}
