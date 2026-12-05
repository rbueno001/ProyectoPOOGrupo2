package app;

import servicio.SistemaMusical;
import vista.javafx.AppFX;

public class Main {

    public static void main(String[] args) {
        // Backend: un unico objeto que guarda todo
        SistemaMusical sistema = new SistemaMusical();

        try {
            sistema.cargarCancionesGuardadas();
        } catch (Exception e) {
            System.err.println("No se pudieron cargar las canciones guardadas: " + e.getMessage());
        }

        // Vista: JavaFX (bloquea hasta que se cierra la ventana)
        AppFX.lanzar(sistema, args);
    }
}