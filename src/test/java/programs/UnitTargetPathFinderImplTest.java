package programs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import java.util.List;
import org.junit.jupiter.api.Test;

class UnitTargetPathFinderImplTest {
  private final UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
  private final Unit start = Units.at(0, 0);

  @Test
  void crossesFieldInMinimumNumberOfSteps() {
    Unit end = Units.at(26, 20);
    List<Edge> path = finder.getTargetPath(start, end, List.of(start, end));
    assertEquals(27, path.size());
    assertCell(path.get(0), 0, 0);
    assertCell(path.get(26), 26, 20);
    for (int i = 1; i < path.size(); i++) {
      assertEquals(i, path.get(i).getX());
      assertTrue(Math.abs(path.get(i).getY() - path.get(i - 1).getY()) <= 1);
    }
  }

  @Test
  void takesShortestDetourAroundWall() {
    Unit end = Units.at(2, 0);
    List<Edge> path = finder.getTargetPath(start, end, List.of(Units.at(1, 0), Units.at(1, 1)));
    assertEquals(5, path.size());
    assertCell(path.get(1), 0, 1);
    assertCell(path.get(2), 1, 2);
    assertCell(path.get(3), 2, 1);
    assertCell(path.get(4), 2, 0);
  }

  @Test
  void cannotLeaveCornerUntilBlockerDies() {
    Unit end = Units.at(2, 2);
    Unit blocker = Units.at(1, 1);
    List<Unit> wall = List.of(Units.at(0, 1), Units.at(1, 0), blocker);
    assertTrue(finder.getTargetPath(start, end, wall).isEmpty());
    blocker.setAlive(false);
    List<Edge> path = finder.getTargetPath(start, end, wall);
    assertEquals(3, path.size());
    assertCell(path.get(1), 1, 1);
  }

  @Test
  void includesStartWhenAlreadyAtTarget() {
    List<Edge> path = finder.getTargetPath(start, start, List.of(start));
    assertEquals(1, path.size());
    assertCell(path.get(0), 0, 0);
  }

  private void assertCell(Edge cell, int x, int y) {
    assertEquals(x, cell.getX());
    assertEquals(y, cell.getY());
  }
}
