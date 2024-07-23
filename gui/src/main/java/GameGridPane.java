import java.util.ArrayList;

import exceptions.LocationOutOfBoundsException;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import objects.Coordinate;
import objects.Grid;
import objects.Location;

public class GameGridPane extends GridPane {
  public static final int MAX_ROWS = 10;

  public static final int MAX_COLS = 10;

  public static final double GRID_GAPS = 2.5;

  public static final int SQUARE_SIZE = 50;

  // GridPane doesn't let you select elements via [row,col], so this
  // array just makes accesses easier
  private final LocationSquare[][] accessGrid;

  // this is the "real" grid where the game is played
  private final Grid realGrid;

  public GameGridPane(Grid realGrid) {
    super();

    this.realGrid = realGrid;
    accessGrid = new LocationSquare[MAX_ROWS][MAX_COLS];

    // draw grid
    for (int row = 0; row < MAX_ROWS; row++) {
      for (int col = 0; col < MAX_COLS; col++) {
        Coordinate c = new Coordinate(row, col);
        LocationSquare ls = new LocationSquare(row, col, SQUARE_SIZE, Color.GRAY, "" + c.getGameCol() + c.getGameRow());
        enableInput(ls);
        accessGrid[row][col] = ls;
        add(ls, col, row);
      }
    }

    setPadding(new Insets(5));
    setHgap(GRID_GAPS);
    setVgap(GRID_GAPS);
  }

  public ArrayList<LocationSquare> getSelected() {
    ArrayList<LocationSquare> ret = new ArrayList<>();
    for (Node n : getChildren()) {
      LocationSquare ls = (LocationSquare) n;
      if (ls.isSelected()) {
        ret.add(ls);
      }
    }
    return ret;
  }

  public ArrayList<LocationSquare> getSuggested() {
    ArrayList<LocationSquare> ret = new ArrayList<>();
    for (Node n : getChildren()) {
      LocationSquare ls = (LocationSquare) n;
      if (ls.isSuggested()) {
        ret.add(ls);
      }
    }
    return ret;
  }

  public void suggestLocationSquares(Coordinate fromCoord, Coordinate toCoord) {
    ArrayList<LocationSquare> suggestions = new ArrayList<>();
    try {
      ArrayList<Coordinate> line = Coordinate.getLine(fromCoord, toCoord);
      for (Coordinate c : line) {
        // skip head
        if (c.equals(fromCoord))
          continue;

        if (!realGrid.at(c).hasShip()) {
          suggestions.add(at(c));
        } else {
          // found ship along suggested path, clear it out and move on
          suggestions.clear();
          return;
        }
      }

      // got this far, go ahead and make suggestion
      for (LocationSquare ls : suggestions) {
        ls.suggest();
      }

    } catch (LocationOutOfBoundsException loobe) {
      System.err.println("Attempting to suggest invalid location!");
    }
  }

  public Grid getRealGrid() {
    return this.realGrid;
  }

  public void reset() {
    for (Node n : this.getChildren()) {
      LocationSquare ls = (LocationSquare) n;
      ls.reset();
    }
  }

  public void resetSuggested() {
    for (LocationSquare ls : getSuggested()) {
      ls.reset();
    }
  }

  public void shipPlaced() throws LocationOutOfBoundsException {
    // check real Grid to see where ship was placed, and update accordingly
    for (int row = 0; row < MAX_ROWS; row++) {
      for (int col = 0; col < MAX_COLS; col++) {
        Coordinate c = new Coordinate(row, col);
        Location l = this.realGrid.at(c);
        // System.out.println("checking Location at " + c + "; " + l.toString());
        if (l.hasShip()) {
          // System.out.println("marking ship at " + c);
          this.at(c).markShip();

          // disable input here too
          disableInput(at(c));
        }
      }
    }
  }

  public void madeGuess(Coordinate c, Location.Status result) throws LocationOutOfBoundsException {
    LocationSquare ls = this.at(c.getGridRow(), c.getGridCol());
    switch (result) {
      case HIT:
        ls.markHit();
        break;
      case MISS:
        ls.markMiss();
        break;
      case UNGUESSED:
        // shouldn't be possible
        break;
      default:
        break;
    }
  }

  /**
   * Dumb way of updating grid based on guess made
   * 
   * @throws LocationOutOfBoundsException
   */
  public void madeGuess() throws LocationOutOfBoundsException {
    for (int row = 0; row < MAX_ROWS; row++) {
      for (int col = 0; col < MAX_COLS; col++) {
        Coordinate c = new Coordinate(row, col);
        Location l = this.realGrid.at(c);
        LocationSquare ls = this.at(c.getGridRow(), c.getGridCol());
        switch (l.getStatus()) {
          case HIT:
            ls.markHit();
            break;
          case MISS:
            ls.markMiss();
            break;
          case UNGUESSED:
            // shouldn't be possible
            break;
          default:
            break;
        }
      }
    }
  }

  private LocationSquare at(Coordinate c) {
    return at(c.getGridRow(), c.getGridCol());
  }

  private LocationSquare at(int row, int col) {
    return accessGrid[row][col];
  }

  /**
   * remove action event listener from LocationSquares to ignore user input
   */
  public void disableInput() {
    for (Node n : getChildren()) {
      LocationSquare ls = (LocationSquare) n;
      disableInput(ls);
    }
  }

  public void disableInput(LocationSquare ls) {
    ls.setOnMouseClicked(null);
  }

  public void enableInput() {
    for (Node n : getChildren()) {
      LocationSquare ls = (LocationSquare) n;
      enableInput(ls);
    }
  }

  public void enableInput(LocationSquare ls) {
    ls.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent t) {
        if (ls.isSelected()) {
          System.out.println("unselected [" + ls.getRow() + ", " + ls.getCol() + "]");
          ls.reset();
        } else {
          System.out.println("selected [" + ls.getRow() + ", " + ls.getCol() + "]");
          ls.select();
        }
      }
    });
  }

}
