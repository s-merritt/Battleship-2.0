package game;

import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.Date;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import objects.User;
import objects.computers.Computer;

import static java.util.Map.entry;

public class GameStateMachine implements Runnable {
  public enum GameStateLabel {
    START,
    USER_PLACE_SHIPS,
    COMPUTER_PLACE_SHIPS,
    USER_MOVE,
    COMPUTER_MOVE,
    USER_WIN,
    COMPUTER_WIN,
    END
  };

  private static final Map<GameStateLabel, GameState> gameStates_ = Map.ofEntries(
      entry(GameStateLabel.START, null),
      entry(GameStateLabel.USER_PLACE_SHIPS, null),
      entry(GameStateLabel.COMPUTER_PLACE_SHIPS, null),
      entry(GameStateLabel.USER_MOVE, null),
      entry(GameStateLabel.COMPUTER_MOVE, null),
      entry(GameStateLabel.USER_WIN, null),
      entry(GameStateLabel.COMPUTER_WIN, null),
      entry(GameStateLabel.END, null));

  private static final Logger logger = LogManager.getLogger(GameStateMachine.class);

  private final Timer timer_ = new Timer();

  private static final long UPDATE_RATE = 500l;

  private GameStateLabel currentState_ = GameStateLabel.START;

  private boolean stopFlag_ = false;

  private Computer computer_;

  private User user_;

  public GameStateMachine(User user, Computer computer) {
    user_ = user;
    computer_ = computer;
  }

  public void doThing() {
    if (stopFlag_) {
      logger.debug("Stop flag raised. Stopping StateMachine.");
      stopTimer();
      return;
    }

    // perform something on current state
    GameState g = gameStates_.get(currentState_);

    if (g.bodySupplier_ != null) {
      boolean res = g.bodySupplier_.get();
    }

    // check if we need to transition
  }

  public void registerGameState(GameStateLabel type, GameState state) {
    gameStates_.replace(type, state);
  }

  public void transitionState(GameStateLabel newState) {
    GameState curState = gameStates_.get(currentState_);

    logger.info("Changing state from " + currentState_.name() + " to " + newState.name());

    // run exit function of current state before we change it
    if (curState.exitSupplier_ != null) {
      logger.info("Current state has an Exit function, calling it now");
      curState.exitSupplier_.get();
    } else {
      logger.info("Current state does not have an Exit function, moving on");
    }
    currentState_ = newState;

    // run entry condition of new state
    curState = gameStates_.get(currentState_);
    if (curState.entrySupplier_ != null) {
      logger.info("New state has an Entry function, calling it now");
      curState.entrySupplier_.get();
    } else {
      logger.info("New state does not have an Entry function, moving on");
    }

    logger.info("State change complete");

  }
  // current curent

  // check that all states are populated. Call this before starting the main loop!
  public boolean validateStates() {
    boolean ret = true;
    for (Map.Entry<GameStateLabel, GameState> entry : gameStates_.entrySet()) {
      if (entry.getValue() == null) {
        ret = false;
        logger.error("GameStateType " + entry.getKey().name() + " did not have a registered GameState.");
        // won't break here so we can catch all entries with null GameStates
      }
    }
    return ret;
  }

  private void startTimer() {
    logger.trace("Starting timer.");
    timer_.scheduleAtFixedRate(new TimerTask() {
      @Override
      public void run() {
        logger.trace("timer looping...");
        doThing();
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
}
