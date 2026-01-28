package battleship;

import exceptions.LocationAlreadyGuessedException;
import exceptions.LocationAlreadyOccupiedException;
import exceptions.LocationOutOfBoundsException;
import game.GameStateMachine;
import game.GameStateMachine.*;
import game.GameStateMachine.GameState.FuncType;
import objects.Coordinate;
import objects.Location.Status;
import objects.Ship;
import objects.computers.Computer;
import objects.computers.HunterComputer;
import objects.users.ConsoleUser;
import util.Timing;

public class ConsoleGame {
  private final ConsoleUser user_;

  private final Computer computer_;

  private final GameStateMachine gameMachine_;

  public ConsoleGame() {
    user_ = new ConsoleUser();
    computer_ = new HunterComputer();
    gameMachine_ = new GameStateMachine(user_, computer_);

    GSStart start = new GSStart(gameMachine_);
    start.register(FuncType.ENTRY, () -> {
      System.out.println("Welcome to Battleship!");
      System.out.println(" ==================== ");
      Timing.pause(2);
      return true;
    });
    gameMachine_.registerGameState(start.LABEL, start);

    // register various functions with the StateMachine
    GSUserPlaceShips userPlaceShips = new GSUserPlaceShips(gameMachine_);
    userPlaceShips.register(FuncType.ENTRY, () -> {
      System.out.println("It's time for you to place your ships.");
      Timing.pause(1);
      System.out.println("We'll start with the largest one and work our way down.");
      Timing.pause(1);
      System.out.println(
          "You will provide a coordinate and orientation for the ship. The ship will placed starting at that coordinate, and place it in the direction that you specified (top-down for vertical ships, left-right for horizontal ships).");
      Timing.pause(2);
      System.out.println(
          "We'll check to make sure that the ship can be placed there first; if the spot you chose was invalid, you can try again");
      Timing.pause(1);
      return true;
    });
    userPlaceShips.register(FuncType.LOOP, () -> {
      Ship s = user_.getNextUnplacedShip();
      if (s != null) {
        // user has another ship to place
        System.out.println("Placing ship of length " + s.getLength() + ", " + s.getName());
        Timing.pause(1);

        // get next placement from user. If cannot place, try again in next loop
        final var co = user_.getNextShipLocation();
        try {
          user_.placeShip(s, co.orientation, co.coordinate);
        } catch (LocationAlreadyOccupiedException e) {
          System.out.println("Overlapping ships detected! Please try again...");
          return false;
        } catch (LocationOutOfBoundsException e) {
          System.out.println("Ship placement was outside of the grid! Please try again...");
          return false;
        }
        // success!
        System.out.print(user_.ToStringShips());
        return true;
      }

      // shouldn't get this far
      return true;
    });
    userPlaceShips.register(FuncType.EXIT, () -> {
      System.out.println("All ships placed!");
      Timing.pause(1);
      return true;
    });
    gameMachine_.registerGameState(userPlaceShips.LABEL, userPlaceShips);

    GSComputerPlaceShips compPlaceShips = new GSComputerPlaceShips(gameMachine_);
    compPlaceShips.register(FuncType.ENTRY, () -> {
      System.out.println("Now it's the computer's turn to place its ships.");
      Timing.pause(1);
      return true;
    });
    compPlaceShips.register(FuncType.LOOP, () -> {
      Ship s = computer_.getNextUnplacedShip();
      if (s != null) {
        // try to place ship. On fail we try again in the next loop
        final var co = computer_.getNextShipLocation();
        try {
          computer_.placeShip(s, co.orientation, co.coordinate);
        } catch (LocationAlreadyOccupiedException | LocationOutOfBoundsException e) {
          return false;
        }
        // success!
        return true;
      }

      // shouldn't get this far
      return true;
    });
    compPlaceShips.register(FuncType.EXIT, () -> {
      System.out.println("Computer finished placing their ships!");
      Timing.pause(1);
      return true;
    });
    gameMachine_.registerGameState(compPlaceShips.LABEL, compPlaceShips);

    GSUserMove userMove = new GSUserMove(gameMachine_);
    userMove.register(FuncType.ENTRY, () -> {
      System.out.println("Your turn to guess!");
      Timing.pause(1);

      return true;
    });

    userMove.register(FuncType.LOOP, () -> {
      System.out.println("Here's what you've guessed so far:");
      Timing.pause(1);
      System.out.print(user_.ToStringGuesses());
      Timing.pause(2);

      Status result;
      while (true) {
        Coordinate guess = user_.getNextGuess();
        try {
          result = computer_.receiveGuess(guess);
          user_.updateGuessGrid(guess, result);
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
        user_.incrementHits();
        System.out.println("HIT, you get to go again!");
      } else if (result == Status.MISS) {
        user_.incrementMisses();
        System.out.println("MISS, your turn is over...");
      } else {
        // error
        System.out.println("Something went wrong!");
        System.exit(1);
      }
      Timing.pause(1);

      return wasHit;
    });

    userMove.register(FuncType.EXIT, () -> {
      System.out.println("Here's a board with your guesses again...");
      Timing.pause(1);
      System.out.print(user_.ToStringGuesses());
      Timing.pause(1);
      return true;
    });
    gameMachine_.registerGameState(userMove.LABEL, userMove);

    GSComputerMove compMove = new GSComputerMove(gameMachine_);
    compMove.register(FuncType.ENTRY, () -> {
      System.out.println("Now it's the computer's turn.");
      return true;
    });

    compMove.register(FuncType.LOOP, () -> {
      boolean madeHit = false;
      Coordinate guess = null;
      Status result;
      while (true) {
        try {
          guess = computer_.getNextGuess();
          result = user_.receiveGuess(guess);
          computer_.updateGuessGrid(guess, result);
          break;
        } catch (Exception e) {
          // no need to tell the user, just try it again
        }
      }
      System.out.println("Computer guess: " + guess);
      Timing.pause(1);

      if (result == Status.HIT) {
        System.out.println("HIT! They get to go again.");
        computer_.incrementHits();
        madeHit = true;
      } else {
        System.out.println("MISS! That's the end of their turn");
        computer_.incrementMisses();
        madeHit = false;
      }

      // computer should check the results to determine
      // what its next guess should be
      computer_.analyzeResult(guess, result);

      Timing.pause(2);
      return madeHit;
    });
    compMove.register(FuncType.EXIT, () -> {
      System.out.println("Here's what the computer has guessed...");
      Timing.pause(1);

      System.out.println("==== Computer's Guesses ====");
      System.out.println(user_.getPlayerGrid().ToStringGuesses());
      Timing.pause(1);
      return true;
    });
    gameMachine_.registerGameState(compMove.LABEL, compMove);

    GSUserWin userWin = new GSUserWin(gameMachine_);
    userWin.register(FuncType.ENTRY, () -> {
      System.out.println("You Win!");
      Timing.pause(1);
      return true;
    });
    gameMachine_.registerGameState(userWin.LABEL, userWin);

    GSComputerWin compWin = new GSComputerWin(gameMachine_);
    compWin.register(FuncType.ENTRY, () -> {
      System.out.println("You Lost! Better luck next time.");
      Timing.pause(1);
      return true;
    });
    gameMachine_.registerGameState(compWin.LABEL, compWin);

    GSEnd end = new GSEnd(gameMachine_);
    end.register(FuncType.ENTRY, () -> {
      System.out.println("\n==== GAME OVER ====");
      Timing.pause(1);
      System.out.println("Thanks for playing!");
      Timing.pause(1);
      return true;
    });
    gameMachine_.registerGameState(end.LABEL, end);

  }

  public void start() {
    gameMachine_.run();
  }

  public static void main(String[] args) {
    ConsoleGame game = new ConsoleGame();

    game.start();
  }
}
