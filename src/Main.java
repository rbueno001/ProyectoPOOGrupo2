import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {

        // Objeto album
        Album album1 = new Album("Un Verano Sin Ti", "imagen");

        // Objeto cancion
        Cancion cancion1 = new Cancion("Titi Me Pregunto", "Reggaeton", "Bad Bunny", "Solista",
                "Bad Bunny", "2022-05-06", album1, 4.5, 1.99);
        album1.getCanciones().add(cancion1);

        // Objeto lista de reproduccion
        ArrayList<Cancion> canciones = new ArrayList<>();
        canciones.add(cancion1);

        ListaReproduccion lista1 = new ListaReproduccion(
                canciones, "2026-10-01", "Para entrenar", 4.4);

        // Mostrar los objetos en consola
        System.out.println(album1);
        System.out.println("\n" + cancion1);
        System.out.println("\n" + lista1);

        // Menu
        Menu menu = new Menu();
        menu.mostrarMenu();
    }
}
