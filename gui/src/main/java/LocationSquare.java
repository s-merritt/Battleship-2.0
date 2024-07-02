import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class LocationSquare extends Rectangle {
  private int row;
  private int col;

  private Color baseColor;

  private boolean isSelected;
  private boolean isSuggested;

  public LocationSquare(int row, int col, int side, Color color) {
    super(side, side);

    this.row = row;
    this.col = col;

    isSelected = false;
    isSuggested = false;

    this.baseColor = color;
    setFill(baseColor);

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

  public boolean isSelected() {
    return this.isSelected;
  }

  public void select() {
    this.isSelected = true;
    this.isSuggested = false;
    setFill(Color.RED);
  }

  public void suggest() {
    this.isSuggested = true;
    this.isSelected = false;
    setFill(Color.LIGHTPINK);
  }

  public boolean isSuggested() {
    return this.isSuggested;
  }

  public void reset() {
    this.isSelected = false;
    this.isSuggested = false;
    setFill(baseColor);
  }

  @Override
  public String toString() {
    return "LocationSquare[row=" + row + ", col=" + col + ", selected=" + isSelected + ", suggested=" + isSuggested
        + "]";
  }

}
