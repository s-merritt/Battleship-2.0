import java.util.ArrayList;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import objects.Coordinate;
import objects.Grid;
import objects.Player;
import objects.Ship;
import objects.User;
import objects.computers.Computer;
import objects.computers.HunterComputer;

public class GameStage extends Stage {
  public enum GameState {
    START,
    USER_PLACE_SHIPS,
    COMPUTER_PLACE_SHIPS,
    USER_MOVE,
    COMPUTER_MOVE,
    END
  };

  private GameState currentState;

  public final int STAGE_WIDTH = 1200;

  public final int STAGE_HEIGHT = 800;

  private GameGridPane playerGrid;

  private GameGridPane computerGrid;

  private User user;

  private Computer computer;

  private boolean userTurn;

  private Label msgToUser;

  private int curShipToPlace = 0;

  public GameStage() {
    super();

    System.out.println("Loading GameStage");

    this.setTitle("Battleship");

    this.user = new User();
    this.computer = new HunterComputer();

    this.computer.setOpponentPlayer(user);
    this.user.setOpponentPlayer(computer);

    // TODO make this an option
    this.userTurn = true;

    this.currentState = GameState.START;

    // add player's grid
    Label playerLbl = new Label("Player Grid");
    playerGrid = new GameGridPane(user.getPlayerGrid());
    VBox playerBox = new VBox(playerLbl, playerGrid);
    playerBox.setAlignment(Pos.TOP_RIGHT);

    // add opponent's grid
    Label oppLbl = new Label("Opponent Grid");
    computerGrid = new GameGridPane(computer.getPlayerGrid()); // TODO
    VBox oppBox = new VBox(oppLbl, computerGrid);
    oppBox.setAlignment(Pos.TOP_LEFT);

    // simple line separator
    // TODO make this not ugly
    Rectangle line = new Rectangle(2, STAGE_HEIGHT / 1.3);
    line.setFill(Color.BLACK);

    HBox hBox = new HBox(oppBox, line, playerBox);
    hBox.setPadding(new Insets(10));
    this.msgToUser = new Label();
    Button placeShipsBtn = new Button("Start Placing Ships");
    placeShipsBtn.setOnAction(new EventHandler<ActionEvent>() {
      @Override
      public void handle(ActionEvent e) {
        msgToUser.setText("Time to place ships");
        placeShipsBtn.setVisible(false);
        currentState = GameState.USER_PLACE_SHIPS;
      }
    });

    Button resetGridBtn = new Button("DEBUG: reset player grid");
    resetGridBtn.setOnAction(new EventHandler<ActionEvent>() {
      @Override
      public void handle(ActionEvent e) {
        computerGrid.reset();
        playerGrid.reset();
      }
    });

    VBox vBox = new VBox(hBox, placeShipsBtn, resetGridBtn, msgToUser);
    vBox.setPadding(new Insets(10));

    Scene scene = new Scene(vBox, STAGE_WIDTH, STAGE_HEIGHT);
    this.setScene(scene);

    Timer watcher = new Timer("Game Watcher");
    watcher.scheduleAtFixedRate(new TimerTask() {
      @Override
      public void run() {
        System.out.println("checking...");
        checkGrid();
      }
    }, new Date(), 500l);

    // stop any Timers
    this.setOnCloseRequest(event -> {
      watcher.cancel();
    });

    System.out.println("Done loading GameStage");
  }

  public void checkGrid() {
    ArrayList<LocationSquare> selected = this.playerGrid.getSelected();
    ArrayList<LocationSquare> suggested = this.playerGrid.getSuggested();

    switch (this.currentState) {
      case START:
        break;
      case USER_PLACE_SHIPS:
        // have we placed all of our ships?
        if (curShipToPlace >= User.NUM_STARTING_SHIPS) {
          System.out.println("All ships placed! Now it's the computer's turn");
          this.currentState = GameState.COMPUTER_PLACE_SHIPS;
          Platform.runLater(new Runnable() {
            @Override
            public void run() {
              msgToUser.setText("All ships placed! Now it's the computer's turn");
            }
          });
          return;
        }
        Platform.runLater(new Runnable() {
          @Override
          public void run() {
            msgToUser.setText("Now placing " + Player.SHIP_NAMES[curShipToPlace] + "; It's length is "
                + Player.SHIP_LENGTHS[curShipToPlace]);
          }
        });

        if (selected.size() == 1) {
          System.out.print(selected.get(0) + "\n");
          suggestShipPlacement(selected.get(0), Player.SHIP_LENGTHS[curShipToPlace]);
        } else if (selected.size() < 1 && suggested.size() > 0) {
          this.playerGrid.resetSuggested();
        } else if (selected.size() > 1) {
          // must choose from suggested squares
          // if (!suggested.contains(selected.get(1))) {
          // // TODO can't trust that index 1 won't be the HEAD we selected....
          // // also once selected, LS is no longer "suggested". Need to revisit this

          // System.err.println("invalid square selected, must choose from selected");
          // selected.get(1).reset();
          // selected.remove(1);
          // } else {
          LocationSquare head = selected.get(0);
          LocationSquare next = selected.get(1);

          // determine orientation based on selections
          Ship.Orientation ort = Ship.Orientation.HORIZONTAL;
          if (head.getCol() == next.getCol()) {
            ort = Ship.Orientation.VERTICAL;
          }

          try {
            this.user.createAndPlaceShip(User.SHIP_LENGTHS[curShipToPlace], User.SHIP_NAMES[curShipToPlace], ort,
                new Coordinate(head.getRow(), head.getCol()));

            // TODO debug only
            this.user.showShips();

            this.playerGrid.shipPlaced();
            this.playerGrid.resetSuggested();
            curShipToPlace++;
            System.out.println("ship placed!");
          } catch (Exception e) {
            System.err.println("uh oh! " + e.getMessage());
          }

        }
        break;
      case COMPUTER_MOVE:
        break;
      case COMPUTER_PLACE_SHIPS:
        break;
      case END:
        break;
      case USER_MOVE:
        break;
      default:
        break;

    }
  }

  public void suggestShipPlacement(LocationSquare ls, int length) {
    final int remaining_ship_len = length - 1; // TODO

    final int head_row = ls.getRow();
    final int head_col = ls.getCol();

    Coordinate head_coord = new Coordinate(head_row, head_col);
    System.out.println("selected head coord: " + head_coord);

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
      System.out.println("maybe suggest coord: " + c);
      int grid_row = c.getGridRow();
      int grid_col = c.getGridCol();
      if (Grid.withinBounds(grid_row, grid_col)) {
        this.playerGrid.suggestLocationSquares(head_coord, c);
      }
    }

    Platform.runLater(new Runnable() {
      @Override
      public void run() {
        // update GUI here
      }
    });
  }

}
