package vista.javafx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.image.ImageView;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import modelo.Cancion;

import java.util.function.BooleanSupplier;

/** Vista independiente para la reproducción a pantalla completa. */
public final class PantallaReproduccion {
    private PantallaReproduccion() { }

    public static Node crear(Cancion cancion, Runnable volver, Runnable anterior,
                             Runnable reproducirPausar, Runnable siguiente,
                             BooleanSupplier estaReproduciendo) {
        VBox contenido = new VBox(18);
        contenido.setAlignment(Pos.CENTER);
        contenido.setPadding(new Insets(20));

        Button btnVolver = new Button("← Volver al catálogo");
        btnVolver.getStyleClass().add("btn-secundario");
        btnVolver.setOnAction(e -> volver.run());
        HBox encabezado = new HBox(btnVolver);
        encabezado.setAlignment(Pos.TOP_LEFT);

        StackPane marco = new StackPane();
        marco.getStyleClass().add("album-art-card");
        marco.setPrefSize(420, 420);
        marco.setMaxSize(420, 420);

        ImageView portada = new ImageView();
        portada.setFitWidth(400);
        portada.setFitHeight(400);
        portada.setPreserveRatio(true);
        portada.setSmooth(true);
        Rectangle recortePortada = new Rectangle(400, 400);
        recortePortada.setArcWidth(30);
        recortePortada.setArcHeight(30);
        portada.setClip(recortePortada);
        Image imagen = CaratulasAlbum.resolver(cancion);
        if (imagen == null) {
            Canvas fallback = new Canvas(400, 400);
            CaratulasAlbum.dibujarFallback(fallback, cancion);
            WritableImage captura = new WritableImage(400, 400);
            fallback.snapshot(null, captura);
            imagen = captura;
        }
        portada.setImage(imagen);
        marco.getChildren().add(portada);

        Button btnAnterior = new Button("⏮");
        btnAnterior.getStyleClass().add("btn-overlay-icon");
        btnAnterior.setOnAction(e -> anterior.run());

        Button btnPlay = new Button(estaReproduciendo.getAsBoolean() ? "⏸" : "▶");
        btnPlay.getStyleClass().add("btn-overlay-play");
        btnPlay.setOnAction(e -> {
            reproducirPausar.run();
            btnPlay.setText(estaReproduciendo.getAsBoolean() ? "⏸" : "▶");
        });

        Button btnSiguiente = new Button("⏭");
        btnSiguiente.getStyleClass().add("btn-overlay-icon");
        btnSiguiente.setOnAction(e -> siguiente.run());

        HBox controles = new HBox(14, btnAnterior, btnPlay, btnSiguiente);
        controles.setAlignment(Pos.CENTER);

        Label titulo = new Label(cancion.getTitulo());
        titulo.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 22px; -fx-font-weight: bold;");
        Label artista = new Label(cancion.getArtista() + " • "
                + (cancion.getAlbum() == null ? "Single" : cancion.getAlbum().getNombre()));
        artista.setStyle("-fx-text-fill: #a0a0a6; -fx-font-size: 15px;");
        VBox metadata = new VBox(4, titulo, artista);
        metadata.setAlignment(Pos.CENTER);

        contenido.getChildren().addAll(encabezado, marco, controles, metadata);
        return contenido;
    }
}
