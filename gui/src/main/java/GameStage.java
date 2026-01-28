import java.util.ArrayList;

import exceptions.LocationAlreadyGuessedException;
import exceptions.LocationAlreadyOccupiedException;
import exceptions.LocationOutOfBoundsException;
import game.GameStateMachine;
import game.GameStateMachine.GSComputerMove;
import game.GameStateMachine.GSComputerPlaceShips;
import game.GameStateMachine.GSComputerWin;
import game.GameStateMachine.GSEnd;
import game.GameStateMachine.GSStart;
import game.GameStateMachine.GSUserMove;
import game.GameStateMachine.GSUserPlaceShips;
import game.GameStateMachine.GSUserWin;
import game.GameStateMachine.GameState.FuncType;
import objects.Coordinate;
import objects.Grid;
import objects.Location;
import objects.Ship;
import objects.Location.Status;
import objects.computers.Computer;
import objects.users.ConsoleUser;
import objects.computers.HunterComputer;
import util.Timing;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GameStage extends Stage {
  public enum GameState {
    START,
    USER_PLACE_SHIPS,
    COMPUTER_PLACE_SHIPS,
    USER_MOVE,
    COMPUTER_MOVE,
    USER_WIN,
    COMPUTER_WIN,
    END
  };

  public final int STAGE_WIDTH = 1400;

  public final int STAGE_HEIGHT = 800;

  private GameGridPane playerGrid;

  private GameGridPane computerGrid;

  private ConsoleUser user;

  private Computer computer;

  private Label msgToUser;

  private GameStateMachine gsm_;

  private static final Logger logger = LogManager.getLogger(GameState.class);

  public GameStage() {
    super();

    logger.debug("Loading GameStage");

    this.setTitle("Battleship");

    this.user = new ConsoleUser();
    this.computer = new HunterComputer();

    // add player's grid
    Label playerLbl = new Label("Player Grid");
    playerLbl.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.BOLD, FontPosture.REGULAR, 14));
    playerGrid = new GameGridPane(user.getPlayerGrid());
    VBox playerBox = new VBox(playerLbl, playerGrid);
    playerBox.setAlignment(Pos.TOP_RIGHT);

    // add opponent's grid
    Label oppLbl = new Label("Opponent Grid");
    oppLbl.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.BOLD, FontPosture.REGULAR, 14));
    computerGrid = new GameGridPane(computer.getPlayerGrid());
    computerGrid.disableInput();
    VBox oppBox = new VBox(oppLbl, computerGrid);
    oppBox.setAlignment(Pos.TOP_LEFT);

    // simple line separator
    Rectangle line = new Rectangle(2, STAGE_HEIGHT / 1.4);
    line.setFill(Color.BLACK);

    HBox gridHBox = new HBox(oppBox, line, playerBox);
    gridHBox.setPadding(new Insets(10));
    gridHBox.setAlignment(Pos.CENTER);
    gridHBox.setSpacing(20.0);

    this.msgToUser = new Label();
    msgToUser.setFont(new Font(20));

    // Create MenuBar at top of window
    MenuBar menuBar = createMenuBar();

    // create text for showing messages to user
    HBox textBox = new HBox(msgToUser);
    textBox.setAlignment(Pos.CENTER);

    // put it all together and set the Scene
    VBox fullVBox = new VBox(menuBar, gridHBox, textBox);
    Scene scene = new Scene(fullVBox, STAGE_WIDTH, STAGE_HEIGHT);
    this.setScene(scene);

    initGSM();
    gsm_.run();

    // perform any cleanup when we close out this window
    this.setOnCloseRequest(event -> {
      cleanup();
    });

    logger.debug("Done loading GameStage");
  }

  public void cleanup() {
    logger.debug("Stopping GameStateMachine...");
    gsm_.raiseStopFlag();
  }

  public void initGSM() {
    gsm_ = new GameStateMachine(user, computer);

    GSStart start = new GSStart(gsm_);
    start.register(FuncType.ENTRY, () -> {
      updateMsgToUser("Welcome to Battleship!");
      return true;
    });
    gsm_.registerGameState(start.LABEL, start);

    GSUserPlaceShips userPlaceShips = new GSUserPlaceShips(gsm_);
    userPlaceShips.register(FuncType.ENTRY, () -> {
      // TODO need to add some kind of delay to give GUI time to show this message
      // before moving on. Timing.pause(...) isn't working
      updateMsgToUser("Time to place your ships");
      return true;
    });
    userPlaceShips.register(FuncType.LOOP, () -> {
      ArrayList<LocationSquare> playerSelected = this.playerGrid.getSelected();
      ArrayList<LocationSquare> playerSuggested = this.playerGrid.getSuggested();

      logger.trace(String.format("num playerSelected: %d, num playerSuggested: %d", playerSelected.size(),
          playerSuggested.size()));

      Ship s = user.getNextUnplacedShip();
      if (s != null) {
        updateMsgToUser("Now placing " + s.getName() + ", which has length " + s.getLength());

        if (playerSelected.size() == 1) {
          logger.trace(playerSelected.get(0) + "\n");
          suggestShipPlacement(playerSelected.get(0), s.getLength());
        } else if (playerSelected.size() < 1 && playerSuggested.size() > 0) {
          this.playerGrid.resetSuggested();
          this.playerGrid.enableInput();
        } else if (playerSelected.size() > 1) {
          // must choose from suggested squares
          // if (!suggested.contains(selected.get(1))) {
          // // TODO can't trust that index 1 won't be the HEAD we selected....
          // // also once selected, LS is no longer "suggested". Need to revisit this

          // logger.error("invalid square selected, must choose from selected");
          // selected.get(1).reset();
          // selected.remove(1);
          // } else {
          LocationSquare head = playerSelected.get(0);
          LocationSquare next = playerSelected.get(1);

          // determine orientation based on selections
          Ship.Orientation ort = Ship.Orientation.HORIZONTAL;
          if (head.getCol() == next.getCol()) {
            ort = Ship.Orientation.VERTICAL;
          }

          try {
            this.user.placeShip(s, ort, new Coordinate(head.getRow(), head.getCol()));

            logger.debug(this.user.ToStringShips());

            // must call shipPlaced AFTER enableInput to enable everything
            // except ship spaces to be selected
            this.playerGrid.enableInput();
            this.playerGrid.shipPlaced();
            this.playerGrid.resetSuggested();
            logger.info("User placed ship " + s.getName());
            return true;
          } catch (Exception e) {
            logger.error("uh oh! Problem while placing ship: " + e.getMessage());
          }
        }
        return false;
      }
      // shouldn't happen
      return false;
    });
    userPlaceShips.register(FuncType.EXIT, () -> {
      updateMsgToUser("Done placing ships");
      Timing.pause(1);
      this.playerGrid.disableInput();
      return true;
    });
    gsm_.registerGameState(userPlaceShips.LABEL, userPlaceShips);

    GSComputerPlaceShips compPlaceShips = new GSComputerPlaceShips(
        gsm_);
    compPlaceShips.register(FuncType.ENTRY, () -> {
      updateMsgToUser("Time for the computer to place its ships");
      return true;
    });
    compPlaceShips.register(FuncType.LOOP, () -> {
      Ship s = computer.getNextUnplacedShip();
      if (s != null) {
        // try to place ship. On fail we try again in the next loop
        final var co = computer.getNextShipLocation();
        try {
          computer.placeShip(s, co.orientation, co.coordinate);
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
      updateMsgToUser("Computer finished placing their ships!");
      Timing.pause(1);
      return true;
    });
    gsm_.registerGameState(compPlaceShips.LABEL, compPlaceShips);

    GSUserMove userMove = new GSUserMove(gsm_);
    userMove.register(FuncType.ENTRY, () -> {
      updateMsgToUser("Your turn to guess!");
      Timing.pause(1);
      return true;
    });
    userMove.register(FuncType.LOOP, () -> {
      updateMsgToUser("Make a guess on the Opponent's grid...");
      computerGrid.enableInput();

      ArrayList<LocationSquare> oppSelected = this.computerGrid.getSelected();

      logger.trace(String.format("num oppSelected: %d", oppSelected.size()));

      if (oppSelected.size() == 1) {
        LocationSquare ls = oppSelected.get(0);
        Coordinate c = new Coordinate(ls.getRow(), ls.getCol());
        updateMsgToUser("You guessed: " + c);
        Timing.pause(1);
        try {
          Location.Status result = this.computer.receiveGuess(c);
          this.user.updateGuessGrid(c, result);
          this.computerGrid.madeGuess(c, result);
          logger.debug(this.user.ToStringGuesses());

          boolean wasHit = false;
          if (result == Status.HIT) {
            wasHit = true;
            user.incrementHits();
            updateMsgToUser("That was a HIT! You get to go again.");
          } else if (result == Status.MISS) {
            user.incrementMisses();
            updateMsgToUser("That was a MISS...");
          }
          Timing.pause(1);
          return wasHit;
        } catch (LocationOutOfBoundsException loobe) {
          logger.error("uh oh! " + loobe.getMessage());
        } catch (LocationAlreadyGuessedException lage) {
          logger.error("uh oh! " + lage.getMessage());
        }
      }
      // must return true so GSM keeps it as user's turn
      return true;
    });
    userMove.register(FuncType.EXIT, () -> {
      updateMsgToUser("Your turn is over.");
      Timing.pause(1);
      return true;
    });
    gsm_.registerGameState(userMove.LABEL, userMove);

    GSComputerMove compMove = new GSComputerMove(gsm_);
    compMove.register(FuncType.ENTRY, () -> {
      updateMsgToUser("Now it's the computer's turn.");
      this.computerGrid.disableInput();
      Timing.pause(1);
      return true;
    });
    compMove.register(FuncType.LOOP, () -> {
      boolean madeHit = false;
      Coordinate guess = null;
      Status result;
      while (true) {
        try {
          guess = computer.getNextGuess();
          result = user.receiveGuess(guess);
          computer.updateGuessGrid(guess, result);
          this.playerGrid.madeGuess();
          break;
        } catch (Exception e) {
          // do nothing
        }
      }
      updateMsgToUser("Computer guessed: " + guess);
      Timing.pause(1);

      if (result == Status.HIT) {
        updateMsgToUser("That was a HIT!");
        computer.incrementHits();
        madeHit = true;
      } else {
        updateMsgToUser("That was a MISS...");
        computer.incrementMisses();
        madeHit = false;
      }

      // computer should check the results to determine
      // what its next guess should be
      computer.analyzeResult(guess, result);

      Timing.pause(1);
      return madeHit;
    });
    compMove.register(FuncType.EXIT, () -> {
      updateMsgToUser("The computer's turn is over");
      Timing.pause(1);

      logger.trace("==== Computer's Guesses ====");
      logger.trace(user.getPlayerGrid().ToStringGuesses());
      return true;
    });

    gsm_.registerGameState(compMove.LABEL, compMove);

    GSUserWin userWin = new GSUserWin(gsm_);
    userWin.register(FuncType.ENTRY, () -> {
      updateMsgToUser("You Win!");
      Timing.pause(1);
      return true;
    });
    gsm_.registerGameState(userWin.LABEL, userWin);

    GSComputerWin compWin = new GSComputerWin(gsm_);
    compWin.register(FuncType.ENTRY, () -> {
      updateMsgToUser("You Lost! Better luck next time.");
      Timing.pause(1);
      return true;
    });
    gsm_.registerGameState(compWin.LABEL, compWin);

    GSEnd end = new GSEnd(gsm_);
    end.register(FuncType.ENTRY, () -> {
      updateMsgToUser("GAME OVER");
      Timing.pause(1);
      updateMsgToUser("Thanks for playing!");
      Timing.pause(1);
      return true;
    });
    gsm_.registerGameState(end.LABEL, end);
  }

  public MenuBar createMenuBar() {
    MenuBar menuBar = new MenuBar();
    final Menu sysMenu = new Menu("System");
    final MenuItem mmItem = new MenuItem("Return to Main Menu");
    mmItem.setOnAction(new EventHandler<ActionEvent>() {
      @Override
      public void handle(ActionEvent e) {
        cleanup();
        close();
      }
    });
    sysMenu.getItems().addAll(mmItem);

    // debug menu
    // TODO make this part of a flag before startup
    final Menu debugMenu = new Menu("DEBUG");
    final MenuItem clearGrids = new MenuItem("Clear Player Grids");
    clearGrids.setOnAction(new EventHandler<ActionEvent>() {
      @Override
      public void handle(ActionEvent e) {
        computerGrid.reset();
        playerGrid.reset();
      }
    });
    debugMenu.getItems().addAll(clearGrids);

    menuBar.getMenus().addAll(sysMenu, debugMenu);
    return menuBar;
  }

  public void updateMsgToUser(String msg) {
    Platform.runLater(new Runnable() {
      @Override
      public void run() {
        msgToUser.setText(msg);
      }
    });
  }

  public void suggestShipPlacement(LocationSquare head, int length) {
    final int remaining_ship_len = length - 1;

    final int head_row = head.getRow();
    final int head_col = head.getCol();

    Coordinate head_coord = new Coordinate(head_row, head_col);
    logger.info("selected head coord: " + head_coord);

    // horizontal check
    int hcol_left = head_col - remaining_ship_len;
    int hcol_right = head_col + remaining_ship_len;

    // vertical check
    int vrow_up = head_row - remaining_ship_len;
    int vrow_down = head_row + remaining_ship_len;

    Coordinate[] coords = {
        new Coordinate(head_row, hcol_left),
        new Coordinate(head_row, hcol_right),
        new Coordinate(vrow_up, head_col),
        new Coordinate(vrow_down, head_col) };

    for (Coordinate c : coords) {
      logger.debug("maybe suggest coord: " + c);
      int grid_row = c.getGridRow();
      int grid_col = c.getGridCol();
      if (Grid.withinBounds(grid_row, grid_col)) {
        this.playerGrid.suggestLocationSquares(head_coord, c);
      }
    }

    // check if none were suggested, let user know
    ArrayList<LocationSquare> sug = this.playerGrid.getSuggested();
    if (sug.isEmpty()) {
      updateMsgToUser("Unable to place ship with location you've selected. Please try again.");
      Timing.pause(1);
      head.reset();
    } else {
      // only allow user to select suggested squares OR de-select the head
      this.playerGrid.disableInput();
      this.playerGrid.enableInput(head);
      for (LocationSquare ls : sug) {
        this.playerGrid.enableInput(ls);
      }
    }

  }
}
