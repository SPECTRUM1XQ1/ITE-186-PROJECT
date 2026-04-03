import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.File;
public class App extends Application {


@Override
public void start(Stage primaryStage) {
    try {

        DatabaseHelper db = new DatabaseHelper();
        db.connect();
        db.createTables();
        db.insertSampleData();
        db.disconnect();

        File fxmlFile = new File("src/fxml/home.fxml");
        Parent root = FXMLLoader.load(fxmlFile.toURI().toURL());
        System.out.println("FXML URL: " + fxmlFile.toURI().toURL());
        
        boolean isMaximized = primaryStage.isMaximized();
        double currentWidth = primaryStage.getWidth();
        double currentHeight = primaryStage.getHeight();
        Scene scene = new Scene(root, currentWidth, currentHeight);
        
        primaryStage.setMaximized(isMaximized);
        primaryStage.setTitle("DagupanGo | Home");
        primaryStage.setScene(scene);
        primaryStage.show();
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    public static void main(String[] args) {
        launch(args);
    }
}