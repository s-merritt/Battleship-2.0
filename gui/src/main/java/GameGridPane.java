import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;

public class GameGridPane extends GridPane {
  public static final int MAX_ROWS = 10;

  public static final int MAX_COLS = 10;

  public static final double GRID_GAPS = 2.5;

  public static final int SQUARE_SIZE = 50;

  public GameGridPane() {
    super();

    // draw grid
    for (int row = 0; row < MAX_ROWS; row++) {
      for (int col = 0; col < MAX_COLS; col++) {
        LocationSquare ls = new LocationSquare(row, col, SQUARE_SIZE, Color.GRAY);
        ls.setOnMouseClicked(new EventHandler<MouseEvent>() {
          @Override
          public void handle(MouseEvent t) {
            ls.setFill(Color.RED);
            System.out.println("selected [" + ls.getRow() + ", " + ls.getCol() + "]");
          }
        });
        add(ls, col, row);
      }
    }

    setPadding(new Insets(5));
    setHgap(GRID_GAPS);
    setVgap(GRID_GAPS);
  }

}
