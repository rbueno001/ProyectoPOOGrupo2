package vista.javafx;

import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import modelo.Administrador;
import modelo.Cancion;
import modelo.Usuario;
import modelo.UsuarioSistema;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

/** Construye la pantalla de catálogo sin mezclarla con el ciclo de vida de la aplicación. */
public final class CatalogoView {
    private CatalogoView() { }

    public static Node crear(UsuarioSistema sesion, List<Cancion> canciones,
                             Consumer<Usuario> editarPerfil, Consumer<Cancion> reproducir,
                             Runnable editarContraseniaAdministrador,
                             Runnable abrirListasGlobales,
                             Runnable cerrarSesion, Function<Cancion, Image> resolverPortada,
                             Function<String, Image> portadaAlternativa, Runnable agregarCancion,
                             Consumer<Cancion> editarCancion,
                             Consumer<Cancion> comprarCancion,
                             Runnable abrirColeccion,
                             Consumer<Cancion> agregarACola,
                             Runnable abrirCola,
                             Runnable mostrarTopTres,
                             Runnable recargarSaldo) {
        String rol = sesion instanceof Administrador ? "ADMINISTRADOR" : "USUARIO";
        Label hola = new Label("¡BIENVENIDO(A)!");
        hola.getStyleClass().add("titulo-seccion");
        Label nombre = new Label(sesion.getNombreCompleto() + " (" + rol + ")");
        nombre.setStyle("-fx-text-fill: #a0a0a6; -fx-font-size: 15px;");

        Label logo = new Label("♫");
        logo.setStyle("-fx-text-fill: #7dd3fc; -fx-font-size: 18px; -fx-font-weight: bold;");
        HBox header = new HBox(12, logo, hola, nombre);
        header.setAlignment(Pos.CENTER_LEFT);

        HBox acciones = new HBox(8);
        acciones.setAlignment(Pos.CENTER_RIGHT);
        if (sesion instanceof Usuario) {
            Button editar = new Button("⚙ Editar perfil");
            editar.setMinWidth(Region.USE_PREF_SIZE);
            editar.getStyleClass().add("btn-secundario");
            editar.setOnAction(e -> editarPerfil.accept((Usuario) sesion));
            acciones.getChildren().add(editar);
        } else if (sesion instanceof Administrador) {
            Button cambiarContrasenia = new Button("⚙ Cambiar contraseña");
            cambiarContrasenia.setMinWidth(Region.USE_PREF_SIZE);
            cambiarContrasenia.getStyleClass().add("btn-secundario");
            cambiarContrasenia.setOnAction(e -> editarContraseniaAdministrador.run());
            Button agregar = new Button("Agregar canción");
            agregar.setMinWidth(Region.USE_PREF_SIZE);
            agregar.getStyleClass().add("btn-secundario");
            agregar.setOnAction(e -> agregarCancion.run());
            acciones.getChildren().addAll(cambiarContrasenia, agregar);
        }

        Label titulo = new Label("🎵 CATÁLOGO MUSICAL");
        titulo.getStyleClass().add("catalogo-titulo");
        Label subtitulo = new Label("Selecciona una canción y pulsa reproducir, o haz doble clic.");
        subtitulo.getStyleClass().add("catalogo-subtitulo");

        FilteredList<Cancion> cancionesFiltradas =
                new FilteredList<>(FXCollections.observableArrayList(canciones), cancion -> true);
        TextField busqueda = new TextField();
        busqueda.setPromptText("Buscar por título, artista, álbum o género");
        busqueda.textProperty().addListener((observable, anterior, texto) -> {
            String termino = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
            cancionesFiltradas.setPredicate(cancion -> termino.isEmpty()
                    || coincide(cancion.getTitulo(), termino)
                    || coincide(cancion.getArtista(), termino)
                    || coincide(cancion.getGenero(), termino)
                    || (cancion.getAlbum() != null
                    && coincide(cancion.getAlbum().getNombre(), termino)));
        });
        ListView<Cancion> lista = new ListView<>(cancionesFiltradas);
        lista.getStyleClass().add("catalogo-lista");
        lista.setPrefHeight(300);
        lista.setPlaceholder(new Label("No hay canciones disponibles."));
        lista.setCellFactory(view -> new ListCell<>() {
            private final ImageView portada = new ImageView();
            private final VBox textos = new VBox(2);
            private final Label cancionTitulo = new Label();
            private final Label metadatos = new Label();
            private final HBox fila = new HBox(12, portada, textos);

            {
                portada.setFitWidth(52);
                portada.setFitHeight(52);
                portada.setPreserveRatio(true);
                portada.setSmooth(true);
                portada.setClip(new Circle(26, 26, 26));
                cancionTitulo.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");
                metadatos.setStyle("-fx-text-fill: #9aa0a6; -fx-font-size: 12px;");
                textos.getChildren().addAll(cancionTitulo, metadatos);
                fila.setAlignment(Pos.CENTER_LEFT);
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                setGraphic(fila);
            }

            @Override
            protected void updateItem(Cancion cancion, boolean vacio) {
                super.updateItem(cancion, vacio);
                if (vacio || cancion == null) {
                    setGraphic(null);
                    return;
                }
                cancionTitulo.setText(cancion.getTitulo());
                metadatos.setText(cancion.getArtista() + " • "
                        + (cancion.getAlbum() == null ? "Single" : cancion.getAlbum().getNombre())
                        + " • ★ " + String.format("%.1f", cancion.getCalificacion()));
                Image imagen = resolverPortada.apply(cancion);
                portada.setImage(imagen == null ? portadaAlternativa.apply(cancion.getTitulo()) : imagen);
                setGraphic(fila);
            }
        });
        lista.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && lista.getSelectionModel().getSelectedItem() != null)
                reproducir.accept(lista.getSelectionModel().getSelectedItem());
        });

        Button reproducirSeleccionada = new Button("▶ REPRODUCIR SELECCIONADA");
        reproducirSeleccionada.setOnAction(e -> {
            Cancion seleccionada = lista.getSelectionModel().getSelectedItem();
            if (seleccionada != null) reproducir.accept(seleccionada);
        });
        FlowPane botonesCancion = Estilos.filaBotones(8, reproducirSeleccionada);
        Button agregarCola = new Button("AGREGAR A COLA");
        agregarCola.getStyleClass().add("btn-secundario");
        agregarCola.setMinWidth(Region.USE_PREF_SIZE);
        agregarCola.disableProperty().bind(lista.getSelectionModel().selectedItemProperty().isNull());
        agregarCola.setOnAction(e -> agregarACola.accept(lista.getSelectionModel().getSelectedItem()));
        botonesCancion.getChildren().add(agregarCola);

        if (sesion instanceof Usuario) {
            Button comprarSeleccionada = new Button("COMPRAR CANCIÓN");
            comprarSeleccionada.getStyleClass().add("btn-secundario");
            comprarSeleccionada.setMinWidth(Region.USE_PREF_SIZE);
            comprarSeleccionada.disableProperty().bind(
                    lista.getSelectionModel().selectedItemProperty().isNull());
            comprarSeleccionada.setOnAction(e ->
                    comprarCancion.accept(lista.getSelectionModel().getSelectedItem()));
            Button coleccion = new Button("MI COLECCIÓN");
            coleccion.getStyleClass().add("btn-secundario");
            coleccion.setMinWidth(Region.USE_PREF_SIZE);
            coleccion.setOnAction(e -> abrirColeccion.run());
            botonesCancion.getChildren().addAll(comprarSeleccionada, coleccion);
        } else if (sesion instanceof Administrador) {
            Button editarSeleccionada = new Button("EDITAR CANCIÓN");
            editarSeleccionada.getStyleClass().add("btn-secundario");
            editarSeleccionada.setMinWidth(Region.USE_PREF_SIZE);
            editarSeleccionada.disableProperty().bind(
                    lista.getSelectionModel().selectedItemProperty().isNull());
            editarSeleccionada.setOnAction(e ->
                    editarCancion.accept(lista.getSelectionModel().getSelectedItem()));
            botonesCancion.getChildren().add(editarSeleccionada);
        }

        Button salir = new Button("CERRAR SESIÓN");
        salir.getStyleClass().add("btn-secundario");
        salir.setOnAction(e -> cerrarSesion.run());

        Button cola = new Button("COLA DE REPRODUCCIÓN");
        cola.getStyleClass().add("btn-secundario");
        cola.setOnAction(e -> abrirCola.run());
        Button topTres = new Button("TOP 3");
        topTres.getStyleClass().add("btn-secundario");
        topTres.setOnAction(e -> mostrarTopTres.run());
        FlowPane utilidades = Estilos.filaBotones(8, cola, topTres);
        if (sesion instanceof Usuario) {
            Button recargar = new Button("RECARGAR SALDO");
            recargar.getStyleClass().add("btn-secundario");
            recargar.setMinWidth(Region.USE_PREF_SIZE);
            recargar.setOnAction(e -> recargarSaldo.run());
            utilidades.getChildren().add(recargar);
        } else if (sesion instanceof Administrador) {
            Button listas = new Button("LISTAS DE USUARIOS");
            listas.getStyleClass().add("btn-secundario");
            listas.setMinWidth(Region.USE_PREF_SIZE);
            listas.setOnAction(e -> abrirListasGlobales.run());
            utilidades.getChildren().add(listas);
        }

        FlowPane cabecera = new FlowPane(12, 8, header, acciones);
        cabecera.setAlignment(Pos.CENTER_LEFT);
        VBox panel = new VBox(16, cabecera, titulo, subtitulo, busqueda, lista,
                botonesCancion, utilidades, Estilos.filaBotones(8, salir));
        panel.getStyleClass().add("tarjeta");
        panel.setMaxWidth(760);
        panel.setMaxHeight(Region.USE_PREF_SIZE);
        return new StackPane(panel);
    }

    private static boolean coincide(String texto, String termino) {
        return texto != null && texto.toLowerCase(Locale.ROOT).contains(termino);
    }
}
