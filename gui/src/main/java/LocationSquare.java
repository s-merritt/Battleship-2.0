import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

public class LocationSquare extends StackPane {
  private int row;
  private int col;

  private Rectangle rect;
  private Text label;

  private Color baseColor;

  private boolean isSelected;
  private boolean isSuggested;

  public LocationSquare(int row, int col, int side, Color color, String label) {
    this.rect = new Rectangle(side, side);
    this.label = new Text(label);

    this.row = row;
    this.col = col;

    isSelected = false;
    isSuggested = false;

    this.baseColor = color;
    rect.setFill(baseColor);

    // TODO scale with side in some manner?
    rect.setArcHeight(30);
    rect.setArcWidth(30);

    getChildren().addAll(this.rect, this.label);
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
    rect.setFill(Color.AQUA);
  }

  public void suggest() {
    this.isSuggested = true;
    this.isSelected = false;
    rect.setFill(Color.AQUAMARINE);
  }

  public boolean isSuggested() {
    return this.isSuggested;
  }

  public void markShip() {
    this.reset();
    rect.setFill(Color.GREEN);
  }

  public void markHit() {
    this.reset();
    rect.setFill(Color.RED);
  }

  public void markMiss() {
    this.reset();
    rect.setFill(Color.BLUE);
  }

  public void reset() {
    this.isSelected = false;
    this.isSuggested = false;
    rect.setFill(baseColor);
  }

  @Override
  public String toString() {
    return "LocationSquare[row=" + row + ", col=" + col + ", selected=" + isSelected + ", suggested=" + isSuggested
        + "]";
  }

}
