package battleship;

import util.Timing;

import objects.computers.*;
import objects.users.ConsoleUser;
import exceptions.LocationAlreadyGuessedException;
import exceptions.LocationOutOfBoundsException;
import objects.*;

import static objects.Location.Status;

/**
 * @class Game
 * 
 *        Contains the game itself, alternating turns until one player is the
 *        winner
 *
 */
public class Game {

  private Computer computer;
  private ConsoleUser user;

  /**
   * keeps track of whose turn it is
   * 
   * true if user's turn, false for computer's turn
   */
  private boolean userTurn;

  /**
   * Default constructor
   */
  public Game() {
    this.computer = new HunterComputer();
    this.user = new ConsoleUser();

    this.userTurn = true; // user goes first for now, randomize this later
  }

  public void UserPlaceShips() {
    this.user.placeShips();
  }

  public void ComputerPlaceShips() {
    System.out.println("Now it's the computers turn to place their ships.");
    Timing.pause(2);
    this.computer.placeShips();
    System.out.println("All done.");
    Timing.pause(1);

    // TODO debug only
    System.out.print(this.computer.getPlayerGrid().ToStringShips());
  }

  /**
   * Checks the number of remaining ships for each player to determine a winner
   * (if there is one at the time)
   * 
   * @return 0 if no winner, 1 if user wins, -1 if computer wins
   */
  public int CheckWin() {
    if (this.user.getNumRemainingShips() == 0)
      return -1;
    else if (this.computer.getNumRemainingShips() == 0)
      return 1;
    else
      return 0;
  }

  public boolean isUserTurn() {
    return this.userTurn;
  }

  public void SwitchTurns() {
    this.userTurn = !this.userTurn;
  }

  public boolean doUserTurn() {
    System.out.println("Your turn to guess!");
    Timing.pause(1);
    System.out.println("Here's what you've guessed so far:");
    Timing.pause(1);
    System.out.println("==== Your Guesses ====");
    System.out.println(this.computer.getPlayerGrid().ToStringGuesses());
    Timing.pause(2);

    Status result;
    while (true) {
      Coordinate guess = this.user.getNextGuess();
      try {
        result = this.computer.receiveGuess(guess);
        this.user.updateGuessGrid(guess, result);
        break;
      } catch (LocationOutOfBoundsException e) {
        System.out.println("That coordinate is out of bounds! Try again...");
        Timing.pause(1);
      } catch (LocationAlreadyGuessedException e) {
        System.out.println("You already guessed that coordinate! Try again...");
        Timing.pause(1);
      }
    }

    boolean wasHit = false;
    if (result == Status.HIT) {
      wasHit = true;
      user.incrementHits();
      System.out.println("HIT, you get to go again!");
    } else if (result == Status.MISS) {
      user.incrementMisses();
      System.out.println("MISS, your turn is over...");
    } else {
      // error
      System.out.println("Something went wrong!");
      System.exit(1);
    }
    Timing.pause(1);
    System.out.println("Here's a board with your guesses again...");
    Timing.pause(1);
    System.out.print(this.user.ToStringGuesses());

    return wasHit;
  }

  public boolean doComputerTurn() {
    System.out.println("Now it's the computer's turn.");
    boolean madeHit = false;
    Coordinate guess = null;
    Status result;
    while (true) {
      try {
        guess = this.computer.getNextGuess();
        result = this.user.receiveGuess(guess);
        this.computer.updateGuessGrid(guess, result);
        break;
      } catch (Exception e) {
        // no need to tell the user, just try it again
      }
    }
    System.out.println("Computer guess: " + guess);
    Timing.pause(1);

    if (result == Location.Status.HIT) {
      System.out.println("HIT! They get to go again.");
      this.computer.incrementHits();
      madeHit = true;
    } else {
      System.out.println("MISS! That's the end of their turn");
      this.computer.incrementMisses();
      madeHit = false;
    }

    // computer should check the results to determine
    // what it's next guess should be
    this.computer.analyzeResult(guess, result);

    System.out.println("Here's what the computer has guessed...");
    Timing.pause(1);

    System.out.println("==== Computer's Guesses ====");
    System.out.println(this.user.getPlayerGrid().ToStringGuesses());

    Timing.pause(2);
    return madeHit;
  }

  /**
   * main function to call for running the game
   * 
   * @return result code (0 is all good, not 0 means error)
   */
  public int Run() {
    System.out.println("Welcome to Battleship!");
    System.out.println(" ==================== ");
    Timing.pause(2);

    UserPlaceShips();
    ComputerPlaceShips();

    while (true) {
      // do game
      if (isUserTurn()) {
        if (doUserTurn()) {
          if (CheckWin() == 1)
            break;
        } else {
          SwitchTurns();
        }
      } else {
        if (doComputerTurn()) {
          if (CheckWin() == -1)
            break;
        } else {
          SwitchTurns();
        }
      }
    }

    System.out.println("\n==== GAME OVER ====");
    Timing.pause(1);

    int winner = CheckWin();
    if (winner == 1) {
      System.out.println("\nHey you won, good job!");
    } else if (winner == -1) {
      System.out.println("\nAw you lost, better luck next time!");
    }
    System.out.println("Thanks for playing!");

    return 0;
  }

  public static void main(String[] args) {
    Game g = new Game();

    g.Run();

  }
}
