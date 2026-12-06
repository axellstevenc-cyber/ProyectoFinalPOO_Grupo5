package com.mycompany.proyectofinal;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        try {
            scene = new Scene(loadFXML("primary"), 1120, 760);
        } catch (IOException | RuntimeException error) {
            Throwable causa = error;
            while (causa.getCause() != null) {
                causa = causa.getCause();
            }
            new Alert(Alert.AlertType.ERROR, "No se pudo iniciar la aplicación. "
                    + "Revisa los archivos guardados y conserva una copia antes de modificarlos.\n"
                    + causa.getMessage()).showAndWait();
            Platform.exit();
            return;
        }
        stage.setScene(scene);
        stage.setTitle("Gestión de eventos");
        stage.setMinWidth(900);
        stage.setMinHeight(650);
        stage.show();
    }

    public static void mostrarPantalla(String nombrePantalla, Object datoPantalla) throws IOException {
        FXMLLoader cargadorFxml = new FXMLLoader(App.class.getResource(nombrePantalla + ".fxml"));
        Parent raiz = cargadorFxml.load();
        raiz.getStylesheets().add(App.class.getResource("estilos.css").toExternalForm());
        Object controlador = cargadorFxml.getController();
        if (controlador instanceof PantallaConContexto) {
            ((PantallaConContexto) controlador).recibirContexto(datoPantalla);
        }
        scene.setRoot(raiz);
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader cargadorFxml = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        Parent raiz = cargadorFxml.load();
        raiz.getStylesheets().add(App.class.getResource("estilos.css").toExternalForm());
        return raiz;
    }

    public static void main(String[] args) {
        launch();
    }

}