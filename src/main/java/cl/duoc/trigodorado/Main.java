package cl.duoc.trigodorado;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Label mensaje = new Label("Trigo Dorado - JavaFX funcionando");

        StackPane root = new StackPane(mensaje);
        Scene scene = new Scene(root, 600, 400);

        stage.setTitle("Trigo Dorado");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}