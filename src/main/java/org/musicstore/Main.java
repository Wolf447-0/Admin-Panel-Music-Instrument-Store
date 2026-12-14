package org.musicstore;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {


        Parent root = FXMLLoader.load(getClass().getResource("/LogIn.fxml"));

        Scene scene = new Scene(root,400,300);
        stage.setScene(scene);
        stage.setTitle("Вход");
        stage.show();
    }
}
