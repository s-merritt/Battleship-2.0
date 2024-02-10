import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class GameStage extends Stage {
  public GameStage() {
    super();
    this.setTitle("Battleship");

    // add player's grid
    GameGridPane playerGrid = new GameGridPane();

    // add opponent's grid
    GameGridPane opponentGrid = new GameGridPane();

    HBox hBox = new HBox(playerGrid, opponentGrid);
    hBox.setPadding(new Insets(10));
    Scene scene = new Scene(hBox, 1200, 800);
    this.setScene(scene);
  }
}
