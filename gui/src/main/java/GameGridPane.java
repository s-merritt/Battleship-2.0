import javafx.geometry.Insets;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class GameGridPane extends GridPane {
  public static final int MAX_ROWS = 10;

  public static final int MAX_COLS = 10;

  public GameGridPane() {
    super();

    // draw grid
    // TODO: replace rectangles with some Location node
    for (int row = 0; row < MAX_ROWS; row++) {
      for (int col = 0; col < MAX_COLS; col++) {
        Rectangle r = new Rectangle(50, 50);
        r.setFill(Color.GREEN);
        this.add(r, col, row);
      }
    }

    // TODO: debug only, find other way to show grid
    this.setGridLinesVisible(true);

    this.setPadding(new Insets(5));
  }

}
