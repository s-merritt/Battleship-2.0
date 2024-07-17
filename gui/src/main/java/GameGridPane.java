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
    int from_row = fromCoord.getGridRow();
    int from_col = fromCoord.getGridCol();
    int to_row = toCoord.getGridRow();
    int to_col = toCoord.getGridCol();

    // vertical
    if (from_col == to_col) {
      for (int i = to_row > from_row ? from_row : to_row; i <= (from_row > to_row ? from_row : to_row); i++) {
        accessGrid[i][from_col].suggest();
      }
    }
    // horizontal
    else if (from_row == to_row) {
      for (int i = to_col > from_col ? from_col : to_col; i <= (from_col > to_col ? from_col : to_col); i++) {
        accessGrid[from_row][i].suggest();
      }
    } else {
      throw new RuntimeException("invalid Coordinate range");
    }

    // keep head coord selected, not suggested
    // TODO there's a smarter way to do this
    accessGrid[from_row][from_col].select();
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
          this.accessGrid[row][col].markShip();
        }
      }
    }
  }

  public void madeGuess(Coordinate c, Location.Status result) throws LocationOutOfBoundsException {
    LocationSquare ls = this.accessGrid[c.getGridRow()][c.getGridCol()];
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
        LocationSquare ls = this.accessGrid[c.getGridRow()][c.getGridCol()];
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

  /**
   * remove action event listener from LocationSquares to ignore user input
   */
  public void disableInput() {
    for (Node n : getChildren()) {
      LocationSquare ls = (LocationSquare) n;
      ls.setOnMouseClicked(null);
    }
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
