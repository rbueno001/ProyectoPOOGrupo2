package app;

import modelo.Album;
import modelo.Cancion;
import modelo.ListaReproduccion;
import servicio.SistemaMusical;
import vista.javafx.AppFX;

import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {

        // Backend: un unico objeto que guarda todo
        SistemaMusical sistema = new SistemaMusical();
        cargarDatosDemo(sistema);

        // Vista: JavaFX (bloquea hasta que se cierra la ventana)
        AppFX.lanzar(sistema, args);
    }

    // Datos de prueba (ya no va a quedar un catalogo vacio con una sola cancion)
    private static void cargarDatosDemo(SistemaMusical sistema) {
        Album album1 = new Album("Un Verano Sin Ti", "src/recursos/albumes/titi_me_pregunto.png");
        Album album2 = new Album("Not For Now", "src/recursos/albumes/not_for_now.png");

        sistema.agregarAlbum(album1);
        sistema.agregarAlbum(album2);

        Cancion cancion1 = new Cancion(
                "Titi Me Pregunto",
                "Reggaeton",
                "Bad Bunny",
                "Solista",
                "Bad Bunny",
                "2022-05-06",
                album1,
                4.5,
                1.99,
                182,
                "src/recursos/audio/titi_me_pregunto.mp3"
        );

        Cancion cancion2 = new Cancion(
                "Not For Now",
                "Jazz Fusion",
                "corto.alto",
                "Banda Jazz",
                "corto.alto",
                "2021-11-26",
                album2,
                4.7,
                2.49,
                324,
                "src/recursos/audio/not_for_now.mp3"
        );

        sistema.agregarCancion(cancion1);
        sistema.agregarCancion(cancion2);

        ArrayList<Cancion> canciones = new ArrayList<>();
        canciones.add(cancion1);
        canciones.add(cancion2);

        sistema.agregarListaReproduccion(
                new ListaReproduccion(canciones, "2026-10-01", "Playlist principal", 4.6));
    }
}
