import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class AppMain extends Application {

  @Override
  public void start(Stage stage) {
    BorderPane bp = new BorderPane();
    VBox vb = new VBox();
    vb.setPadding(new Insets(10));
    vb.setSpacing(8);
    bp.setCenter(vb);

    Text title = new Text("Battleship");
    title.setFont(new Font(45));

    Button newGameBtn = new Button("New Game");
    newGameBtn.setOnAction(new EventHandler<ActionEvent>() {
      @Override
      public void handle(ActionEvent e) {
        GameStage gs = new GameStage();
        gs.show();
      }
    });

    Button quitBtn = new Button("Quit");
    quitBtn.setCancelButton(true);
    quitBtn.setOnAction(new EventHandler<ActionEvent>() {
      @Override
      public void handle(ActionEvent e) {
        Alert confirm = new Alert(AlertType.CONFIRMATION, "Are you sure you want to quit?", ButtonType.YES,
            ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES)
          Platform.exit();
      }
    });

    vb.getChildren().addAll(title, newGameBtn, quitBtn);

    Scene scene = new Scene(bp, 640, 480);
    stage.setTitle("Battleship");
    stage.setScene(scene);
    stage.show();
  }

  public static void main(String[] args) {
    launch();
  }

}