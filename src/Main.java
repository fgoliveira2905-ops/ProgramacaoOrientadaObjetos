        /*
         * Trabalho Prático de POO - 2026/2027 - Grupo G05
         * Tema: T06 - Os meus cromos
         * Elementos do grupo:
         * 1. Duarte Lima - 56003
         * 2. Fernando Oliveira - 56568
         * 3. Matheus Cipriano - 56630
         * 4. Simão Santos - 56983

*/

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("principal.fxml"));
        stage.setTitle("Os Meus Cromos");
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}