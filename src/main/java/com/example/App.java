package com.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private static GameClient clienteJogo = null;

    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("janela.fxml"));
        scene = new Scene(root); 
        
        stage.setScene(scene);
        stage.setTitle("Jogo de Go");
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void setClienteJogo(GameClient cliente) {
        clienteJogo = cliente;
    }

    public static GameClient getClienteJogo() {
        return clienteJogo;
    }

    public static void main(String[] args) {
        launch();
    }

}