import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class GameStage extends Stage {
  public final int STAGE_WIDTH = 1200;

  public final int STAGE_HEIGHT = 800;

  public GameStage() {
    super();
    this.setTitle("Battleship");

    // add player's grid
    Label playerLbl = new Label("Player Grid");
    GameGridPane playerGrid = new GameGridPane();
    VBox playerBox = new VBox(playerLbl, playerGrid);
    playerBox.setAlignment(Pos.TOP_RIGHT);

    // add opponent's grid
    Label oppLbl = new Label("Opponent Grid");
    GameGridPane opponentGrid = new GameGridPane();
    VBox oppBox = new VBox(oppLbl, opponentGrid);
    oppBox.setAlignment(Pos.TOP_LEFT);

    // simple line separator
    // TODO make this not ugly
    Rectangle line = new Rectangle(2, STAGE_HEIGHT / 1.3);
    line.setFill(Color.BLACK);

    HBox hBox = new HBox(oppBox, line, playerBox);
    hBox.setPadding(new Insets(10));
    Scene scene = new Scene(hBox, STAGE_WIDTH, STAGE_HEIGHT);
    this.setScene(scene);
  }
}
