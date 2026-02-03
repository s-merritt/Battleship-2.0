package objects;

import java.util.HashMap;
import java.util.Map;

import exceptions.LocationAlreadyGuessedException;
import exceptions.LocationAlreadyOccupiedException;
import exceptions.LocationOutOfBoundsException;
import interfaces.Resettable;
import objects.Ship.Orientation;

/**
 * Abstract Player class, contains important player data for the game
 */
public abstract class Player implements Resettable {
  /**
   * starting number of ships
   */
  public static final int NUM_STARTING_SHIPS = 5;

  /**
   * ship lengths
   */
  public static final int[] SHIP_LENGTHS = { 5, 4, 3, 3, 2 };

  /**
   * default ship names
   */
  public static final String[] SHIP_NAMES = { "Aircraft Carrier", "Battleship", "Missile Cruiser", "Submarine",
      "Patrol Boat" };

  /**
   * number of ships each player starts with
   */
  private int numRemainingShips = 5;

  /**
   * number of hits the player has made
   */
  private int numHits = 0;

  /**
   * number of misses the player has made
   */
  private int numMisses = 0;

  /**
   * contains all ships placed by Player
   */
  private Grid playerGrid;

  /**
   * array of player ships
   */
  private Map<Integer, Ship> ships;

  /**
   * Grid to track the results of guesses made by Player
   */
  protected Grid guessGrid;

  /**
   * default constructor
   */
  public Player() {
    this.playerGrid = new Grid();
    this.ships = new HashMap<Integer, Ship>(NUM_STARTING_SHIPS);
    this.guessGrid = new Grid();
    // each ship will get initialized later
  }

  /**
   * Returns the next Ship to place, or null if
   * all ships have been placed.
   * 
   * @return Ship
   */
  public Ship getNextUnplacedShip() {
    int idx = numShipsPlaced();
    if (idx < SHIP_NAMES.length)
      return new Ship(SHIP_LENGTHS[idx], SHIP_NAMES[idx]);
    else
      return null;
  }

  public void createAndPlaceShip(int length, String name, Orientation orientation, Coordinate head)
      throws LocationAlreadyOccupiedException, LocationOutOfBoundsException {

    // create new ship and add to hashmap
    Ship s = new Ship(length, name);

    // attempt to place ship
    placeShip(s, orientation, head);
  }

  public void placeShip(Ship s, Orientation ort, Coordinate head)
      throws LocationAlreadyOccupiedException, LocationOutOfBoundsException {
    s.setOrientation(ort);
    s.setHead(head);

    this.playerGrid.setShip(s);
    this.ships.put(s.getID(), s);
  }

  /**
   * Returns number of Ships this Player has placed
   * on their grid
   * 
   * @return int number of Ships
   */
  public int numShipsPlaced() {
    return this.ships.size();
  }

  /**
   * Player's Grid getter
   */
  public Grid getPlayerGrid() {
    return this.playerGrid;
  }

  public Grid getGuessGrid() {
    return this.guessGrid;
  }

  /**
   * numShips getter
   * 
   * @return numShips
   */
  public int getNumRemainingShips() {
    return this.numRemainingShips;
  }

  /**
   * numHits getter
   * 
   * @return numHits
   */
  public int getNumHits() {
    return this.numHits;
  }

  /**
   * numMisses getter
   * 
   * @return numMisses
   */
  public int getNumMisses() {
    return this.numMisses;
  }

  /**
   * increments numHits
   */
  public void incrementHits() {
    this.numHits++;
  }

  /**
   * increments numMisses
   */
  public void incrementMisses() {
    this.numMisses++;
  }

  /**
   * decrements numShips
   */
  public void loseShip() {
    this.numRemainingShips--;
  }

  public Location.Status receiveGuess(Coordinate c)
      throws LocationAlreadyGuessedException, LocationOutOfBoundsException {
    // receive a guessed Coordinate from the opponent
    // check if that guess is a hit/miss on our board and return the result
    int id = this.playerGrid.checkLocationForShip(c);

    if (id > 0) {
      loseShipHealth(id);
      if (shipWasSunk(id)) {
        loseShip();
      }
      return Location.Status.HIT;
    } else {
      return Location.Status.MISS;
    }
  }

  public void updateGuessGrid(Coordinate c, Location.Status status) {
    Location l = null;
    try {
      l = guessGrid.at(c);
    } catch (LocationOutOfBoundsException e) {
      return;
    }

    switch (status) {
      case HIT:
        l.markHit();
        break;
      case MISS:
        l.markMiss();
        break;
      default:
        break;
    }
  }

  /**
   * Decrements the health of the Ship with the given ID
   * 
   * @param id
   */
  public void loseShipHealth(int id) {
    this.ships.get(id).decrementHealth();
    ;
  }

  /**
   * Checks if the ship with the given id was sunk
   * 
   * @param id
   */
  public boolean shipWasSunk(int id) {
    return this.ships.get(id).isSunk();
  }

  /**
   * Shows the guess of the current player on the given opponent's board
   */
  public String ToStringGuesses() {
    String str = " ===== Your Guesses =====\n";
    str += this.guessGrid.ToStringGuesses();
    return str;
  }

  /**
   * Shows the ships of the player on their on grid
   */
  public String ToStringShips() {
    String str = " ====== Your Board ====== \n";
    str += this.playerGrid.ToStringShips();
    return str;
  }

  public abstract CoordOrt getNextShipLocation();

  @Deprecated
  public abstract void placeShips();

  public abstract Coordinate getNextGuess();

  /**
   * Resets the Player's data to what it would be at the start of the game
   */
  @Override
  public void Reset() {
    this.numHits = 0;
    this.numMisses = 0;
    this.numRemainingShips = NUM_STARTING_SHIPS;
    this.playerGrid = new Grid();
    this.ships = new HashMap<Integer, Ship>(NUM_STARTING_SHIPS);
  }

  /**
   * Simple Pair class implementation to return a Coordinate and Orientation
   */
  public static class CoordOrt {
    public Coordinate coordinate;
    public Orientation orientation;

    public CoordOrt(Coordinate coord, Orientation ort) {
      this.coordinate = coord;
      this.orientation = ort;
    }
  }

}