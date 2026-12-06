package app;

import servicio.SistemaMusical;
import vista.cli.ConsolaMusical;
import vista.javafx.AppFX;
import java.util.Arrays;

public class Main {

    public static void main(String[] args) {
        // Backend: un unico objeto que guarda todo
        SistemaMusical sistema = new SistemaMusical();

        try {
            sistema.cargarCancionesGuardadas();
        } catch (Exception e) {
            System.err.println("No se pudieron cargar las canciones guardadas: " + e.getMessage());
        }

        if (Arrays.asList(args).contains("--cli")) {
            new ConsolaMusical(sistema).ejecutar();
            return;
        }

        // Vista: JavaFX (bloquea hasta que se cierra la ventana)
        AppFX.lanzar(sistema, args);
    }
}