package factupro.client;

import javafx.application.Application;

/** Lanceur séparé de MainApp : permet de démarrer depuis un jar sans module JavaFX déclaré. */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
