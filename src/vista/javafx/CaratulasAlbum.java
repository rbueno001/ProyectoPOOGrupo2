package vista.javafx;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import modelo.Cancion;

import java.io.File;
import java.nio.file.Paths;

/** Resuelve y dibuja las carátulas de los álbumes en un solo lugar. */
public final class CaratulasAlbum {
    private CaratulasAlbum() { }

    public static Image resolver(Cancion cancion) {
        if (cancion == null || cancion.getAlbum() == null) return null;
        String ruta = cancion.getAlbum().getCaratula();
        if (ruta == null || ruta.isBlank()) return null;

        String nombre = new File(ruta).getName();
        java.net.URL recurso = CaratulasAlbum.class.getResource("/recursos/albumes/" + nombre);
        if (recurso != null) {
            try { return new Image(recurso.toExternalForm(), true); }
            catch (Exception ignored) { }
        }

        String[] candidatos = {
            ruta,
            Paths.get(System.getProperty("user.dir"), ruta).toString(),
            Paths.get(System.getProperty("user.dir"), "src", "recursos", "albumes", nombre).toString(),
            Paths.get(System.getProperty("user.dir"), "ProyectoPOOGrupo2", "src", "recursos", "albumes", nombre).toString()
        };
        for (String candidato : candidatos) {
            File archivo = new File(candidato);
            if (archivo.isFile()) {
                try { return new Image(archivo.toURI().toString(), true); }
                catch (Exception ignored) { return null; }
            }
        }
        return null;
    }

    public static void dibujarFallback(Canvas canvas, Cancion cancion) {
        GraphicsContext g = canvas.getGraphicsContext2D();
        double w = canvas.getWidth(), h = canvas.getHeight();
        g.setFill(Color.web("#0d0d12"));
        g.fillRect(0, 0, w, h);
        g.setFill(Color.web("#18232d"));
        g.fillRoundRect(16, 16, w - 32, h - 32, 28, 28);
        g.setFill(Color.WHITE);
        g.setFont(javafx.scene.text.Font.font("System", 78));
        String titulo = cancion == null ? "♫" : cancion.getTitulo();
        String[] palabras = titulo.trim().split("\\s+");
        String iniciales = palabras.length > 1
                ? (palabras[0].substring(0, 1) + palabras[1].substring(0, 1)).toUpperCase()
                : titulo.substring(0, 1).toUpperCase();
        g.fillText(iniciales, 125, 210);
        g.setFont(javafx.scene.text.Font.font("System", 22));
        g.fillText(cancion == null ? "" : cancion.getArtista(), 35, 320);
        g.setFont(javafx.scene.text.Font.font("System", 16));
        g.fillText(cancion == null || cancion.getAlbum() == null ? "Single" : cancion.getAlbum().getNombre(), 35, 350);
    }
}
