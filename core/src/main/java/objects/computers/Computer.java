package objects.computers;

import java.util.LinkedList;
import java.util.Random;

import exceptions.LocationAlreadyOccupiedException;
import exceptions.LocationOutOfBoundsException;
import objects.Coordinate;
import objects.Grid;
import objects.Location;
import objects.Player;
import objects.Ship.Orientation;

public abstract class Computer extends Player {

  protected boolean foundShip;

  protected LinkedList<Coordinate> nextGuesses;

  protected Random rand;

  public Computer() {
    this.foundShip = false;
    this.nextGuesses = new LinkedList<Coordinate>();
    this.rand = new Random();
  }

  public abstract void analyzeResult(Coordinate guess, Location.Status result);

  public final Coordinate makeRandomGuess() {
    // random guess on the grid
    int row = rand.nextInt(Grid.MAX_ROWS);
    int col = rand.nextInt(Grid.MAX_COLS);

    return new Coordinate(row, col);
  }

  public void addGuess(Coordinate coord) {
    this.nextGuesses.push(coord);
  }

  @Override
  public Coordinate getNextGuess() {
    return hasGuesses() ? nextGuesses.pop() : makeRandomGuess();
  }

  public boolean hasGuesses() {
    return !this.nextGuesses.isEmpty();
  }

  @Override
  public CoordOrt getNextShipLocation() {
    // pick a random head/orientation
    Coordinate head = new Coordinate(rand.nextInt(10), rand.nextInt(10));
    Orientation ort = rand.nextInt(2) == 0 ? Orientation.HORIZONTAL : Orientation.VERTICAL;

    // if we got this far, success!
    return new CoordOrt(head, ort);
  }

  /**
   * Computer places their ships randomly on the board
   */
  @Override
  public void placeShips() {
    for (int i = 0; i < NUM_STARTING_SHIPS;) {
      // random place on the grid
      int len = SHIP_LENGTHS[i];
      String ship_name = SHIP_NAMES[i];
      Coordinate head = new Coordinate(rand.nextInt(10), rand.nextInt(10));
      Orientation orientation = rand.nextInt(2) == 0 ? Orientation.HORIZONTAL : Orientation.VERTICAL;

      // try to place the ship, only increment the counter if we succeed, else the
      // computer will have to try again
      try {
        this.createAndPlaceShip(len, ship_name, orientation, head);
        i++;
      } catch (LocationAlreadyOccupiedException e) {
        // do nothing, try again
      } catch (LocationOutOfBoundsException e) {
        // do nothing, try again
      }
    }
  }
}
