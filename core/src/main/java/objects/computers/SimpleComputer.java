package objects.computers;

import objects.Coordinate;
import objects.Location.Status;

/**
 * Simple Computer class. It will only make random guesses against the player
 */
public class SimpleComputer extends Computer {
  /**
   * Default constructor
   */
  public SimpleComputer() {
    super();
  }

  @Override
  public void analyzeResult(Coordinate guess, Status result) {
    // such a simple computer does not learn from his actions!
  }

}
