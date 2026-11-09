package vista.javafx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import modelo.Usuario;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** Pantalla de selección de perfil y acceso al sistema. */
public final class PantallaLogin {
    private PantallaLogin() { }

    public static Node crear(List<Usuario> usuarios,
                             Function<Usuario, ImageView> crearAvatar,
                             Consumer<Usuario> entrar,
                             Consumer<Usuario> configurar,
                             Runnable accesoManual,
                             Runnable volver) {
        VBox contenido = new VBox(18);
        contenido.setAlignment(Pos.CENTER_LEFT);

        HBox encabezado = new HBox(16);
        encabezado.setAlignment(Pos.CENTER_LEFT);
        Label logo = new Label("♫");
        logo.setStyle("-fx-text-fill: #7dd3fc; -fx-font-size: 28px; -fx-font-weight: bold;");
        VBox intro = new VBox(4);
        Label titulo = new Label("// ACCESO A PERFILES");
        titulo.getStyleClass().add("titulo-seccion");
        Label subtitulo = new Label("Selecciona un perfil e ingresa tu contraseña");
        subtitulo.getStyleClass().add("subtitulo");
        intro.getChildren().addAll(titulo, subtitulo);
        encabezado.getChildren().addAll(logo, intro);

        HBox perfiles = new HBox(18);
        perfiles.setAlignment(Pos.CENTER_LEFT);
        perfiles.setFillHeight(true);
        for (Usuario usuario : usuarios) {
            VBox tarjeta = new VBox(10);
            tarjeta.getStyleClass().add("perfil-tarjeta");
            tarjeta.setAlignment(Pos.CENTER);
            tarjeta.setPadding(new Insets(16));
            tarjeta.setPrefWidth(170);

            ImageView avatar = crearAvatar.apply(usuario);
            avatar.setFitWidth(74);
            avatar.setFitHeight(74);
            avatar.setPreserveRatio(true);
            avatar.setClip(new Circle(37, 37, 37));
            avatar.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 10, 0.2, 0, 3);");

            Label nombre = new Label(usuario.getNombreCompleto());
            nombre.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
            nombre.setWrapText(true);
            nombre.setMaxWidth(140);
            nombre.setAlignment(Pos.CENTER);

            Label etiquetaUsuario = new Label("@" + usuario.getNombreUsuario());
            etiquetaUsuario.setStyle("-fx-text-fill: #a0a0a6; -fx-font-size: 11px;");

            Button btnEntrar = new Button("Entrar");
            btnEntrar.getStyleClass().add("btn-secundario");
            btnEntrar.setOnAction(e -> entrar.accept(usuario));

            Button btnConfigurar = new Button("Configurar");
            btnConfigurar.getStyleClass().add("btn-secundario");
            btnConfigurar.setOnAction(e -> configurar.accept(usuario));

            HBox acciones = new HBox(8, btnEntrar, btnConfigurar);
            acciones.setAlignment(Pos.CENTER);
            tarjeta.getChildren().addAll(avatar, nombre, etiquetaUsuario, acciones);
            perfiles.getChildren().add(tarjeta);
        }

        Button btnManual = new Button("INICIAR CON USUARIO Y CONTRASEÑA");
        btnManual.getStyleClass().add("btn-secundario");
        btnManual.setOnAction(e -> accesoManual.run());
        Button btnVolver = new Button("VOLVER");
        btnVolver.getStyleClass().add("btn-secundario");
        btnVolver.setOnAction(e -> volver.run());

        VBox panel = new VBox(18, encabezado, perfiles, new HBox(12, btnManual, btnVolver));
        panel.getStyleClass().add("tarjeta");
        panel.setMaxWidth(820);
        contenido.getChildren().add(panel);
        return contenido;
    }
}
