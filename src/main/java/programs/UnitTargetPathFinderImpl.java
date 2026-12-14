package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;
import domain.Battlefield;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

public final class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
  private static final int[][] DIRECTIONS = {
    {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
  };

  @Override
  public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
    Edge start = new Edge(attackUnit.getxCoordinate(), attackUnit.getyCoordinate());
    int targetX = targetUnit.getxCoordinate();
    int targetY = targetUnit.getyCoordinate();
    if (!Battlefield.contains(start.getX(), start.getY())
        || !Battlefield.contains(targetX, targetY)) {
      return List.of();
    }

    boolean[][] closed = new boolean[Battlefield.WIDTH][Battlefield.HEIGHT];
    for (Unit unit : existingUnitList) {
      if (unit.isAlive() && Battlefield.contains(unit.getxCoordinate(), unit.getyCoordinate())) {
        closed[unit.getxCoordinate()][unit.getyCoordinate()] = true;
      }
    }
    closed[targetX][targetY] = false;
    closed[start.getX()][start.getY()] = true;

    Edge[][] previous = new Edge[Battlefield.WIDTH][Battlefield.HEIGHT];
    Queue<Edge> queue = new ArrayDeque<>();
    queue.add(start);
    while (!queue.isEmpty()) {
      Edge current = queue.remove();
      if (current.getX() == targetX && current.getY() == targetY) {
        return restorePath(current, previous);
      }

      for (int[] direction : DIRECTIONS) {
        int x = current.getX() + direction[0];
        int y = current.getY() + direction[1];
        if (!Battlefield.contains(x, y) || closed[x][y]) {
          continue;
        }
        closed[x][y] = true;
        previous[x][y] = current;
        queue.add(new Edge(x, y));
      }
    }
    return List.of();
  }

  private List<Edge> restorePath(Edge current, Edge[][] previous) {
    List<Edge> path = new ArrayList<>();
    while (current != null) {
      path.add(current);
      current = previous[current.getX()][current.getY()];
    }
    Collections.reverse(path);
    return path;
  }
}
