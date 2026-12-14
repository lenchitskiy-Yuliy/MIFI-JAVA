package domain;

public final class Battlefield {
  public static final int WIDTH = 27;
  public static final int HEIGHT = 21;
  public static final int ARMY_DEPTH = 3;

  private Battlefield() {}

  public static boolean contains(int x, int y) {
    return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
  }
}
