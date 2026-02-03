package game;

import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.function.Supplier;
import java.util.Date;
import java.util.HashMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import interfaces.Resettable;
import objects.Player;
import objects.computers.Computer;
import objects.users.ConsoleUser;

public class GameStateMachine implements Runnable, Resettable {
  public enum GameStateLabel {
    NO_CHANGE,
    START,
    USER_PLACE_SHIPS,
    COMPUTER_PLACE_SHIPS,
    USER_MOVE,
    COMPUTER_MOVE,
    USER_WIN,
    COMPUTER_WIN,
    END
  };

  private static final Map<GameStateLabel, GameState> gameStates_ = new HashMap<>();

  private static final Logger logger = LogManager.getLogger(GameStateMachine.class);

  private final Timer timer_ = new Timer("GameStateMachine");

  private static final long UPDATE_RATE = 500l;

  private GameStateLabel currentState_ = GameStateLabel.START;

  private boolean stopFlag_ = false;

  private Computer computer_;

  private ConsoleUser user_;

  public GameStateMachine(ConsoleUser user, Computer computer) {
    user_ = user;
    computer_ = computer;
  }

  private void mainLoop() {
    if (stopFlag_) {
      logger.debug("Stop flag raised. Stopping StateMachine.");
      stopTimer();
      return;
    }

    // perform something on current state
    GameState g = gameStates_.get(currentState_);
    GameStateLabel res = g.onLoop();

    // check if we need to transition
    if (needTransition(res)) {
      transitionState(res);
    }
  }

  private boolean needTransition(GameStateLabel t) {
    return t != GameStateLabel.NO_CHANGE && currentState_ != t;
  }

  public void registerGameState(GameStateLabel type, GameState state) {
    gameStates_.put(type, state);
  }

  private void transitionState(GameStateLabel newState) {
    GameState curState = gameStates_.get(currentState_);

    logger.info("Changing state from " + currentState_.name() + " to " + newState.name());

    curState.onExit();
    currentState_ = newState;

    // run entry condition of new state
    curState = gameStates_.get(currentState_);

    GameStateLabel res = curState.onEntry();

    logger.info("State change complete");

    // onEntry may also need a transition, so check for that too
    // doing this in a recursive call to make order of operations clear
    if (needTransition(res)) {
      logger.trace("State change needed! Transition to " + res.name());
      transitionState(res);
    }

  }

  // check that all states are populated. Call this before starting the main loop!
  public boolean validateStates() {
    return true;
    // TODO don't need entry for NO_CHANGE state
    // return
    // gameStates_.keySet().containsAll(Arrays.asList(GameStateLabel.values()));
  }

  private void startTimer() {
    logger.trace("Starting timer.");

    transitionState(GameStateLabel.START);
    timer_.scheduleAtFixedRate(new TimerTask() {
      @Override
      public void run() {
        logger.trace("timer looping...");
        mainLoop();
      }
    }, new Date(), UPDATE_RATE);
  }

  private void stopTimer() {
    logger.trace("Stopping timer.");
    timer_.cancel();
  }

  public void raiseStopFlag() {
    stopFlag_ = true;
  }

  @Override
  public void run() {
    if (!validateStates()) {
      logger.fatal("Unable to start StateMachine due to invalid states");
      return;
    }

    startTimer();
  }

  /**
   * Checks the number of remaining ships for each player to determine
   * if there is a winner
   * 
   * @return 0 if no winner, 1 if user wins, -1 if computer wins
   */
  public int checkWin() {
    if (user_.getNumRemainingShips() == 0)
      return -1;
    else if (computer_.getNumRemainingShips() == 0)
      return 1;
    else
      return 0;
  }

  /**
   * Resets both players and the StateMachine back to START
   */
  @Override
  public void Reset() {
    user_.Reset();
    computer_.Reset();

    transitionState(GameStateLabel.START);
  }

  // NOTE: many of these states will appear the same, but this gives us the
  // flexibility to add specific tasks for each state (e.g. logging) without
  // duplicating code across multiple implementations

  public static abstract class GameState {
    public enum FuncType {
      ENTRY,
      LOOP,
      EXIT
    }

    public final String NAME = "Generic";
    public final GameStateLabel LABEL = GameStateLabel.NO_CHANGE;

    protected Supplier<Boolean> entrySupplier_;

    protected Supplier<Boolean> loopSupplier_;

    protected Supplier<Boolean> exitSupplier_;

    protected GameStateMachine gsm_;

    protected GameState(GameStateMachine gsm) {
      gsm_ = gsm;
    }

    protected GameState(GameStateMachine gsm, Supplier<Boolean> entry, Supplier<Boolean> loop, Supplier<Boolean> exit) {
      this(gsm);
      entrySupplier_ = entry;
      loopSupplier_ = loop;
      exitSupplier_ = exit;
    }

    public GameStateLabel onEntry() {
      if (entrySupplier_ == null) {
        logger.trace("New state does not have an Entry function, moving on");
        logger.trace("called parent's onEntry function, which returns LABEL = " + this.LABEL.name());
        return this.LABEL;
      }
      logger.trace("New state has an Entry function, calling it now");
      entrySupplier_.get();
      logger.trace("Finished Entry function");
      return LABEL;
    }

    public GameStateLabel onLoop() {
      if (loopSupplier_ == null) {
        logger.trace("State did not have a Loop function, moving on");
        return LABEL;
      }
      logger.trace("Running on Loop function");
      loopSupplier_.get();
      logger.trace("Finished Loop function");
      return LABEL;
    }

    public GameStateLabel onExit() {
      if (exitSupplier_ == null) {
        logger.trace("Current state does not have an Exit function, moving on");
        return LABEL;
      }
      logger.trace("Current state has an Exit function, calling it now");
      exitSupplier_.get();
      logger.trace("Finished Exit function");
      return LABEL;
    }

    public void register(Supplier<Boolean> entry, Supplier<Boolean> loop, Supplier<Boolean> exit) {
      entrySupplier_ = entry;
      loopSupplier_ = loop;
      exitSupplier_ = exit;
    }

    public void register(Supplier<Boolean> entry, Supplier<Boolean> loop) {
      register(entry, loop, null);
    }

    public void register(Supplier<Boolean> entry) {
      register(entry, null, null);
    }

    public void register(FuncType type, Supplier<Boolean> func) {
      switch (type) {
        case ENTRY:
          entrySupplier_ = func;
          break;
        case LOOP:
          loopSupplier_ = func;
          break;
        case EXIT:
          exitSupplier_ = func;
          break;
      }
    }
  }

  public static class GSStart extends GameState {
    public final String NAME = "Start";
    public final GameStateLabel LABEL = GameStateLabel.START;

    public GSStart(GameStateMachine gsm) {
      super(gsm);
    }

    @Override
    public GameStateLabel onEntry() {
      logger.trace("Calling Entry func for START state");
      super.onEntry();
      return GameStateLabel.USER_PLACE_SHIPS;
    }
  }

  public static class GSUserPlaceShips extends GameState {
    public final String NAME = "User Place Ships";
    public final GameStateLabel LABEL = GameStateLabel.USER_PLACE_SHIPS;

    public GSUserPlaceShips(GameStateMachine gsm) {
      super(gsm);
    }

    @Override
    public GameStateLabel onLoop() {
      // should operate under the assumption that loopSupplier is for placing one ship
      // at a time

      logger.trace("Entering loop of UserPlaceShips state");

      if (loopSupplier_.get()) {
        logger.debug("User successfully placed a ship");
      } else {
        logger.debug("User failed to place a ship this time and will need to try again");
      }

      if (gsm_.user_.numShipsPlaced() == Player.NUM_STARTING_SHIPS) {
        logger.debug("User completed ship placement. Moving on.");
        return GameStateLabel.COMPUTER_PLACE_SHIPS;
      }
      return LABEL;
    }
  }

  public static class GSComputerPlaceShips extends GameState {
    public final String NAME = "Computer Place Ships";
    public final GameStateLabel LABEL = GameStateLabel.COMPUTER_PLACE_SHIPS;

    public GSComputerPlaceShips(GameStateMachine gsm) {
      super(gsm);
    }

    @Override
    public GameStateLabel onLoop() {
      logger.trace("Entering loop of ComputerPlaceShips state");

      loopSupplier_.get();

      logger.trace("Computer num ships placed: " + gsm_.computer_.numShipsPlaced());

      if (gsm_.computer_.numShipsPlaced() == Player.NUM_STARTING_SHIPS) {
        logger.debug("Computer completed ship placement. Moving on.");
        return GameStateLabel.USER_MOVE;
      }
      return LABEL;
    }
  }

  public static class GSUserMove extends GameState {
    public final String NAME = "User Move";
    public final GameStateLabel LABEL = GameStateLabel.USER_MOVE;

    public GSUserMove(GameStateMachine gsm) {
      super(gsm);
    }

    @Override
    public GameStateLabel onLoop() {
      logger.trace("Entering loop of UserMove state");

      // user makes a guess, result should be true if hit
      boolean res = loopSupplier_.get();

      if (!res) {
        return GameStateLabel.COMPUTER_MOVE;
      }

      // need to check if user wins before they can make another guess
      if (gsm_.checkWin() == 1) {
        return GameStateLabel.USER_WIN;
      }

      // else they can guess again
      return LABEL;
    }
  }

  public static class GSComputerMove extends GameState {
    public final String NAME = "Computer Move";
    public final GameStateLabel LABEL = GameStateLabel.COMPUTER_MOVE;

    public GSComputerMove(GameStateMachine gsm) {
      super(gsm);
    }

    @Override
    public GameStateLabel onLoop() {
      logger.trace("Entering loop of ComputerMove state");

      // computer makes a guess, result should be true if hit
      boolean res = loopSupplier_.get();

      if (!res) {
        return GameStateLabel.USER_MOVE;
      }

      // need to check if computer wins before it can make another guess
      if (gsm_.checkWin() == -1) {
        return GameStateLabel.COMPUTER_WIN;
      }

      // else computer can guess again
      return LABEL;
    }
  }

  public static class GSUserWin extends GameState {
    public final String NAME = "User Win";
    public final GameStateLabel LABEL = GameStateLabel.USER_WIN;

    public GSUserWin(GameStateMachine gsm) {
      super(gsm);
    }

    @Override
    public GameStateLabel onEntry() {
      super.onEntry();

      return GameStateLabel.END;
    }
  }

  public static class GSComputerWin extends GameState {
    public final String NAME = "Computer Win";
    public final GameStateLabel LABEL = GameStateLabel.COMPUTER_WIN;

    public GSComputerWin(GameStateMachine gsm) {
      super(gsm);
    }

    @Override
    public GameStateLabel onEntry() {
      super.onEntry();

      return GameStateLabel.END;
    }
  }

  public static class GSEnd extends GameState {
    public final String NAME = "End";
    public final GameStateLabel LABEL = GameStateLabel.END;

    public GSEnd(GameStateMachine gsm) {
      super(gsm);
    }

    @Override
    public GameStateLabel onEntry() {
      super.onEntry();

      logger.debug("Entered END state. Raising stop flag.");
      gsm_.raiseStopFlag();
      return GameStateLabel.END;
    }
  }
}
