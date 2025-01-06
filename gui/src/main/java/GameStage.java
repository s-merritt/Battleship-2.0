import java.util.ArrayList;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

import exceptions.LocationAlreadyGuessedException;
import exceptions.LocationOutOfBoundsException;
import objects.Coordinate;
import objects.Grid;
import objects.Location;
import objects.Player;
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
import javafx.scene.control.Button;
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

  private GameState currentState;

  public final int STAGE_WIDTH = 1400;

  public final int STAGE_HEIGHT = 800;

  private GameGridPane playerGrid;

  private GameGridPane computerGrid;

  private ConsoleUser user;

  private Computer computer;

  private Label msgToUser;

  private Timer gameWatcher;

  private int curShipToPlace = 0;

  private static final Logger logger = LogManager.getLogger(GameState.class);

  public GameStage() {
    super();

    logger.debug("Loading GameStage");

    this.setTitle("Battleship");

    this.user = new ConsoleUser();
    this.computer = new HunterComputer();

    this.currentState = GameState.START;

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

    Button placeShipsBtn = new Button("Start Placing Ships");
    placeShipsBtn.setOnAction(new EventHandler<ActionEvent>() {
      @Override
      public void handle(ActionEvent e) {
        msgToUser.setText("Time to place ships");
        placeShipsBtn.setVisible(false);
        currentState = GameState.USER_PLACE_SHIPS;
      }
    });
    HBox btnBox = new HBox(placeShipsBtn);
    btnBox.setAlignment(Pos.CENTER);

    // Create MenuBar at top of window
    MenuBar menuBar = createMenuBar();

    // create text for showing messages to user
    HBox textBox = new HBox(msgToUser);
    textBox.setAlignment(Pos.CENTER);

    // put it all together and set the Scene
    VBox fullVBox = new VBox(menuBar, gridHBox, btnBox, textBox);
    Scene scene = new Scene(fullVBox, STAGE_WIDTH, STAGE_HEIGHT);
    this.setScene(scene);

    this.gameWatcher = new Timer("Game Watcher");
    startWatcher();

    // perform any cleanup when we close out this window
    this.setOnCloseRequest(event -> {
      cleanup();
    });

    logger.debug("Done loading GameStage");
  }

  public void cleanup() {
    logger.debug("Stopping GameWatcher...");
    gameWatcher.cancel();
  }

  public void startWatcher() {
    logger.debug("Starting GameWatcher...");

    gameWatcher.scheduleAtFixedRate(new TimerTask() {
      @Override
      public void run() {
        logger.trace("checking...");
        checkGrid();
      }
    }, new Date(), 500l);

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

  public void checkGrid() {
    ArrayList<LocationSquare> playerSelected = this.playerGrid.getSelected();
    ArrayList<LocationSquare> playerSuggested = this.playerGrid.getSuggested();
    ArrayList<LocationSquare> oppSelected = this.computerGrid.getSelected();

    switch (this.currentState) {
      case START:
        break;
      case USER_PLACE_SHIPS:
        // have we placed all of our ships?
        if (curShipToPlace >= ConsoleUser.NUM_STARTING_SHIPS) {
          logger.info("All ships placed! Now it's the computer's turn");
          this.currentState = GameState.COMPUTER_PLACE_SHIPS;
          updateMsgToUser("All ships placed! Now it's the computer's turn");

          // user shouldn't be touching their own grid at this point
          this.playerGrid.disableInput();

          return;
        }
        updateMsgToUser("Now placing " + Player.SHIP_NAMES[curShipToPlace] + "; It's length is "
            + Player.SHIP_LENGTHS[curShipToPlace]);

        if (playerSelected.size() == 1) {
          logger.trace(playerSelected.get(0) + "\n");
          suggestShipPlacement(playerSelected.get(0), Player.SHIP_LENGTHS[curShipToPlace]);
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
            this.user.createAndPlaceShip(ConsoleUser.SHIP_LENGTHS[curShipToPlace],
                ConsoleUser.SHIP_NAMES[curShipToPlace], ort,
                new Coordinate(head.getRow(), head.getCol()));

            logger.debug(this.user.ToStringShips());

            // must call shipPlaced AFTER enableInput to enable everything
            // except ship spaces to be selected
            this.playerGrid.enableInput();
            this.playerGrid.shipPlaced();
            this.playerGrid.resetSuggested();
            curShipToPlace++;
            logger.info("ship placed!");
          } catch (Exception e) {
            logger.error("uh oh! " + e.getMessage());
          }

        }
        break;
      case COMPUTER_PLACE_SHIPS:
        Timing.pause(1);
        this.computer.placeShips();
        logger.debug(this.computer.ToStringShips());
        logger.info("computer placed ships!");
        updateMsgToUser("Computer has placed their ships");
        this.currentState = GameState.USER_MOVE;
        Timing.pause(1);
        updateMsgToUser("The game begins!");
        Timing.pause(1);
        break;
      case COMPUTER_MOVE:
        updateMsgToUser("Now it's the computer's turn");
        this.computerGrid.disableInput();
        Timing.pause(1);

        try {
          Coordinate comGuess = this.computer.getNextGuess();
          updateMsgToUser("Computer guessed: " + comGuess);
          Status result = this.user.receiveGuess(comGuess);
          this.computer.updateGuessGrid(comGuess, result);
          this.playerGrid.madeGuess();
          logger.debug(this.user.ToStringGuesses());

          Timing.pause(1);
          switch (result) {
            case HIT:
              updateMsgToUser("That was a HIT!");
              break;
            case MISS:
              updateMsgToUser("That was a MISS...");
              this.currentState = GameState.USER_MOVE;
              break;
            case UNGUESSED:
              // shouldn't be possible
              break;
            default:
              break;

          }
          Timing.pause(1);
        } catch (LocationOutOfBoundsException loobe) {
          logger.error("uh oh! " + loobe.getMessage());
        } catch (LocationAlreadyGuessedException lage) {
          logger.error("uh oh! " + lage.getMessage());
        }

        if (user.getNumRemainingShips() == 0) {
          this.currentState = GameState.COMPUTER_WIN;
        }

        break;
      case USER_MOVE:
        updateMsgToUser("Make a guess on the Opponent's grid...");
        computerGrid.enableInput();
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

            switch (result) {
              case HIT:
                updateMsgToUser("That was a HIT!");
                break;
              case MISS:
                updateMsgToUser("That was a MISS...");
                this.currentState = GameState.COMPUTER_MOVE;
                break;
              case UNGUESSED:
                // shouldn't be possible
                break;
              default:
                break;

            }
            Timing.pause(1);

          } catch (LocationOutOfBoundsException loobe) {
            logger.error("uh oh! " + loobe.getMessage());
          } catch (LocationAlreadyGuessedException lage) {
            logger.error("uh oh! " + lage.getMessage());
          }

          if (computer.getNumRemainingShips() == 0) {
            this.currentState = GameState.USER_WIN;
          }

        }
        break;
      case USER_WIN:
        updateMsgToUser("You win!");
        Timing.pause(1);
        this.currentState = GameState.END;
        break;
      case COMPUTER_WIN:
        updateMsgToUser("You lost!");
        Timing.pause(1);
        this.currentState = GameState.END;
        break;
      case END:
        updateMsgToUser("GAME OVER");
        break;
      default:
        break;

    }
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
