import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class LocationSquare extends Rectangle {
  private int row;
  private int col;

  public LocationSquare(int row, int col, int side, Color color) {
    super(side, side);

    this.row = row;
    this.col = col;

    setFill(color);

    // TODO scale with side in some manner?
    setArcHeight(30);
    setArcWidth(30);

  }

  public int getRow() {
    return row;
  }

  public int getCol() {
    return col;
  }

}
