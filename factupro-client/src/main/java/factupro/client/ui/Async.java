package factupro.client.ui;

import javafx.concurrent.Task;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** Exécute un appel réseau hors du thread JavaFX (l'interface ne se fige pas), puis revient sur le thread UI. */
public final class Async {

    private Async() {}

    public static <T> void run(Callable<T> travail, Consumer<T> succes) {
        Task<T> tache = new Task<>() {
            @Override
            protected T call() throws Exception {
                return travail.call();
            }
        };
        tache.setOnSucceeded(e -> succes.accept(tache.getValue()));
        tache.setOnFailed(e -> Dialogs.erreur(tache.getException()));
        Thread t = new Thread(tache, "factupro-io");
        t.setDaemon(true);
        t.start();
    }
}
