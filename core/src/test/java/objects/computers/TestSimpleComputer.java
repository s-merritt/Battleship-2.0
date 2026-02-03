package objects.computers;

import exceptions.LocationAlreadyGuessedException;
import exceptions.LocationOutOfBoundsException;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;
import objects.Coordinate;
import objects.Location;

/**
 * Unit tests objects.Coordinate
 */
public class TestSimpleComputer extends TestCase {
  /**
   * Create the test case
   * 
   * @param testname name of the test case
   */
  public TestSimpleComputer(String testname) {
    super(testname);
  }

  /**
   * @return the suite of tests being tested
   */
  public static Test suite() {
    return new TestSuite(TestSimpleComputer.class);
  }

  public void testConstructor() {
    SimpleComputer sc = new SimpleComputer();

    assertFalse(sc.foundShip);
    assertNotNull(sc.nextGuesses);
    assertNotNull(sc.rand);
  }

  public void testMakeGuess() throws LocationAlreadyGuessedException, LocationOutOfBoundsException {
    SimpleComputer sc1 = new SimpleComputer();
    SimpleComputer sc2 = new SimpleComputer();

    Coordinate guess = sc1.getNextGuess();
    var res = sc2.receiveGuess(guess);

    assertEquals(res, Location.Status.MISS);
    sc1.incrementMisses();
    sc1.updateGuessGrid(guess, res);
    assertEquals(1, sc1.getNumMisses());

    // check guess grid to make sure miss was marked
    int num_misses_found = 0;
    for (Location[] row : sc1.getGuessGrid().data())
      for (Location l : row)
        if (l.getStatus() == Location.Status.MISS)
          num_misses_found++;
    assertEquals(1, num_misses_found);

  }
}