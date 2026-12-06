package vista.javafx;

import cr.ac.ucenfotec.dl.daos.DAOListaReproduccion.ListaGuardada;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import javafx.util.StringConverter;
import modelo.Album;
import modelo.Cancion;
import modelo.Usuario;
import modelo.UsuarioSistema;
import servicio.SistemaMusical;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class AppFX extends Application {

    private static SistemaMusical sistema;
    private Stage stage;
    private StackPane pantalla;
    private HBox barInferior;

    // Estado del reproductor activo
    private Cancion cancionActual;
    private final Deque<Cancion> colaReproduccion = new ArrayDeque<>();
    private boolean detenerAlFinalizarCola;
    private UsuarioSistema sesionActual;
    private boolean enReproduccion = false;
    private int tiempoSegundos = 0;
    private Timeline timelineReproduccion;
    private Label lblTiempoActual;
    private Label lblTiempoTotal;
    private Slider sliderProgreso;
    private Button btnPlayPauseBottom;
    private Label lblTrackBottom;
    private Label lblArtistBottom;

    public static void lanzar(SistemaMusical s, String[] args) {
        sistema = s;
        launch(AppFX.class, args);
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setTitle("OOPmusic");
        BorderPane raiz = new BorderPane();
        raiz.getStyleClass().add("raiz");
        raiz.setTop(crearBarraVentana());

        // Fondo dinamico canvas
        Canvas fondo = new Canvas();
        fondo.setManaged(false);
        fondo.widthProperty().addListener(o -> dibujarRejilla(fondo));
        fondo.heightProperty().addListener(o -> dibujarRejilla(fondo));

        pantalla = new StackPane();
        StackPane contenedorCentral = new StackPane(fondo, pantalla);
        fondo.widthProperty().bind(contenedorCentral.widthProperty());
        fondo.heightProperty().bind(contenedorCentral.heightProperty());
        raiz.setCenter(contenedorCentral);

        // Barra inferior de reproduccion compacta y centrada
        barInferior = crearBarraInferiorPlayer();
        barInferior.setVisible(false);
        barInferior.setManaged(false);
        barInferior.setMaxWidth(760);
        barInferior.setPrefWidth(760);
        StackPane contenedorBarra = new StackPane(barInferior);
        contenedorBarra.setPadding(new Insets(0, 0, 12, 0));
        BorderPane.setAlignment(contenedorBarra, Pos.CENTER);
        raiz.setBottom(contenedorBarra);

        Scene scene = new Scene(raiz, 1050, 750);
        Estilos.aplicar(scene);
        habilitarRedimensionamiento(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();

        iniciarTimelineReproductor();
        menuPrincipal(null);
    }

    private HBox crearBarraVentana() {
        Label titulo = new Label(stage.getTitle());
        titulo.setStyle("-fx-text-fill: #f5f5f5; -fx-font-size: 12px;");
        titulo.setMouseTransparent(true);

        HBox zonaArrastre = new HBox(titulo);
        zonaArrastre.setAlignment(Pos.CENTER_LEFT);
        zonaArrastre.setPadding(new Insets(0, 12, 0, 12));
        HBox.setHgrow(zonaArrastre, Priority.ALWAYS);

        double[] offset = new double[2];
        zonaArrastre.setOnMousePressed(e -> {
            offset[0] = e.getScreenX() - stage.getX();
            offset[1] = e.getScreenY() - stage.getY();
        });
        zonaArrastre.setOnMouseDragged(e -> {
            if (e.isPrimaryButtonDown() && !stage.isMaximized()) {
                stage.setX(e.getScreenX() - offset[0]);
                stage.setY(e.getScreenY() - offset[1]);
            }
        });
        zonaArrastre.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                stage.setMaximized(!stage.isMaximized());
            }
        });

        Button minimizar = botonVentana("−", "Minimizar", () -> stage.setIconified(true));
        Button maximizar = botonVentana("□", "Maximizar", () -> stage.setMaximized(!stage.isMaximized()));
        stage.maximizedProperty().addListener((obs, anterior, maximizada) -> {
            maximizar.setText(maximizada ? "❐" : "□");
            maximizar.getTooltip().setText(maximizada ? "Restaurar" : "Maximizar");
            maximizar.setAccessibleText(maximizar.getTooltip().getText());
        });
        Button cerrar = botonVentana("×", "Cerrar", stage::close);
        HBox barra = new HBox(zonaArrastre, minimizar, maximizar, cerrar);
        barra.setStyle("-fx-background-color: #000000;");
        return barra;
    }

    private Button botonVentana(String texto, String descripcion, Runnable accion) {
        Button boton = new Button(texto);
        boton.setPrefSize(44, 32);
        boton.setMinSize(44, 32);
        boton.setTooltip(new Tooltip(descripcion));
        boton.setAccessibleText(descripcion);
        String estilo = "-fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 0;"
                + " -fx-background-radius: 0; -fx-background-color: ";
        boton.styleProperty().bind(javafx.beans.binding.Bindings.when(boton.hoverProperty())
                .then(estilo + "#242424;").otherwise(estilo + "transparent;"));
        boton.setOnAction(e -> accion.run());
        return boton;
    }

    private void habilitarRedimensionamiento(Scene escena) {
        double[] inicio = new double[6];
        escena.addEventFilter(MouseEvent.MOUSE_MOVED, e -> escena.setCursor(cursorBorde(escena, e)));
        escena.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            Cursor cursor = cursorBorde(escena, e);
            escena.setCursor(cursor);
            if (e.getButton() != MouseButton.PRIMARY || cursor == Cursor.DEFAULT) {
                return;
            }
            inicio[0] = e.getScreenX();
            inicio[1] = e.getScreenY();
            inicio[2] = stage.getX();
            inicio[3] = stage.getY();
            inicio[4] = stage.getWidth();
            inicio[5] = stage.getHeight();
            e.consume();
        });
        escena.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
            Cursor cursor = escena.getCursor();
            if (!e.isPrimaryButtonDown() || cursor == Cursor.DEFAULT || stage.isMaximized()) {
                return;
            }
            boolean oeste = cursor == Cursor.W_RESIZE || cursor == Cursor.NW_RESIZE || cursor == Cursor.SW_RESIZE;
            boolean este = cursor == Cursor.E_RESIZE || cursor == Cursor.NE_RESIZE || cursor == Cursor.SE_RESIZE;
            boolean norte = cursor == Cursor.N_RESIZE || cursor == Cursor.NW_RESIZE || cursor == Cursor.NE_RESIZE;
            boolean sur = cursor == Cursor.S_RESIZE || cursor == Cursor.SW_RESIZE || cursor == Cursor.SE_RESIZE;
            if (oeste || este) {
                double cambio = (e.getScreenX() - inicio[0]) * (oeste ? -1 : 1);
                double ancho = Math.max(stage.getMinWidth(), inicio[4] + cambio);
                if (oeste) {
                    stage.setX(inicio[2] + inicio[4] - ancho);
                }
                stage.setWidth(ancho);
            }
            if (norte || sur) {
                double cambio = (e.getScreenY() - inicio[1]) * (norte ? -1 : 1);
                double alto = Math.max(stage.getMinHeight(), inicio[5] + cambio);
                if (norte) {
                    stage.setY(inicio[3] + inicio[5] - alto);
                }
                stage.setHeight(alto);
            }
            e.consume();
        });
        escena.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> escena.setCursor(cursorBorde(escena, e)));
    }

    private Cursor cursorBorde(Scene escena, MouseEvent evento) {
        if (stage.isMaximized()) {
            return Cursor.DEFAULT;
        }
        double borde = 5;
        boolean oeste = evento.getSceneX() < borde;
        boolean este = evento.getSceneX() >= escena.getWidth() - borde;
        if (evento.getSceneY() < borde) {
            return oeste ? Cursor.NW_RESIZE : este ? Cursor.NE_RESIZE : Cursor.N_RESIZE;
        }
        if (evento.getSceneY() >= escena.getHeight() - borde) {
            return oeste ? Cursor.SW_RESIZE : este ? Cursor.SE_RESIZE : Cursor.S_RESIZE;
        }
        return oeste ? Cursor.W_RESIZE : este ? Cursor.E_RESIZE : Cursor.DEFAULT;
    }

    private void iniciarTimelineReproductor() {
        timelineReproduccion = new Timeline(new KeyFrame(Duration.millis(250), e -> {
            if (cancionActual != null) {
                if (enReproduccion && ReproductorAudio.isFinalizada()) {
                    if (sistema.getCanciones().size() > 1) {
                        siguienteCancion();
                    } else {
                        enReproduccion = false;
                        actualizarTextosPlayer();
                    }
                }
                if (enReproduccion && ReproductorAudio.getUltimoError() != null) {
                    enReproduccion = false;
                    Alert alerta = new Alert(Alert.AlertType.WARNING,
                            ReproductorAudio.getUltimoError(), ButtonType.OK);
                    alerta.setHeaderText("Error durante la reproducción");
                    alerta.show();
                    ReproductorAudio.limpiarError();
                    actualizarTextosPlayer();
                }
                double duracionReal = ReproductorAudio.getDuracionSegundos();
                int duracionTotal = duracionReal > 0
                        ? (int) Math.round(duracionReal) : cancionActual.getDuracionSegundos();
                if (ReproductorAudio.isReproduciendo()) {
                    tiempoSegundos = (int) Math.round(ReproductorAudio.getTiempoActualSegundos());
                    if (duracionTotal > 0 && tiempoSegundos >= duracionTotal) {
                        tiempoSegundos = duracionTotal;
                    }
                }
                actualizarProgresoUI();
            }
        }));
        timelineReproduccion.setCycleCount(Animation.INDEFINITE);
        timelineReproduccion.play();
    }

    private void actualizarProgresoUI() {
        if (cancionActual == null) return;

        double duracionReal = ReproductorAudio.getDuracionSegundos();
        int duracionTotal = duracionReal > 0
                ? (int) Math.round(duracionReal) : cancionActual.getDuracionSegundos();
        int tiempoActual = Math.max(0, Math.min(tiempoSegundos, duracionTotal));
        String tStr = formatearTiempo(tiempoActual);
        String totalStr = formatearTiempo(duracionTotal);

        if (lblTiempoActual != null) lblTiempoActual.setText(tStr);
        if (lblTiempoTotal != null) lblTiempoTotal.setText(totalStr);
        if (sliderProgreso != null && !sliderProgreso.isValueChanging()) {
            double pct = duracionTotal > 0 ? (tiempoActual / (double) duracionTotal) * 100 : 0;
            sliderProgreso.setValue(pct);
        }
    }

    private String formatearTiempo(int segundos) {
        int minAcc = segundos / 60;
        int secAcc = segundos % 60;
        return String.format("%d:%02d", minAcc, secAcc);
    }

    // ===============================================================
    // BARRA INFERIOR DE REPRODUCCIÓN
    // ===============================================================

    private HBox crearBarraInferiorPlayer() {
        VBox bar = new VBox(8);
        bar.getStyleClass().add("reproductor-bar");
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(10, 18, 10, 18));
        bar.setFillWidth(true);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setPrefWidth(760);

        HBox controles = new HBox(14);
        controles.setAlignment(Pos.CENTER_LEFT);
        controles.setFillHeight(true);
        controles.setMaxWidth(Double.MAX_VALUE);

        VBox infoTrack = new VBox(2);
        lblTrackBottom = new Label("Seleccione una canción");
        lblTrackBottom.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-font-size: 13px;");
        lblTrackBottom.setMaxWidth(Double.MAX_VALUE);
        lblTrackBottom.setEllipsisString("...");
        lblTrackBottom.setTextOverrun(OverrunStyle.ELLIPSIS);
        lblArtistBottom = new Label("Ninguna reproducción activa");
        lblArtistBottom.setStyle("-fx-text-fill: #8e8e93; -fx-font-size: 11px;");
        lblArtistBottom.setMaxWidth(Double.MAX_VALUE);
        lblArtistBottom.setEllipsisString("...");
        lblArtistBottom.setTextOverrun(OverrunStyle.ELLIPSIS);
        infoTrack.getChildren().addAll(lblTrackBottom, lblArtistBottom);
        infoTrack.setMinWidth(140);
        infoTrack.setPrefWidth(190);
        infoTrack.setMaxWidth(240);
        HBox.setHgrow(infoTrack, Priority.ALWAYS);

        Button btnPrev = new Button("⏮");
        btnPrev.getStyleClass().add("btn-player-icon");
        btnPrev.setOnAction(e -> anteriorCancion());

        btnPlayPauseBottom = new Button("▶");
        btnPlayPauseBottom.getStyleClass().add("btn-play-circle");
        btnPlayPauseBottom.setOnAction(e -> togglePlayPause());

        Button btnNext = new Button("⏭");
        btnNext.getStyleClass().add("btn-player-icon");
        btnNext.setOnAction(e -> siguienteCancion());

        HBox ctrlCenter = new HBox(8, btnPrev, btnPlayPauseBottom, btnNext);
        ctrlCenter.setAlignment(Pos.CENTER);

        Label iconVol = new Label("🔊");
        Slider sliderVol = new Slider(0, 100, 80);

        sliderVol.setMinWidth(75);
        sliderVol.setPrefWidth(75);
        sliderVol.setMaxWidth(75);
        sliderVol.setMinSize(75, 18);
        sliderVol.setMaxSize(75, 18);
        HBox.setHgrow(sliderVol, Priority.NEVER);

        sliderVol.valueProperty().addListener((obs, oldV, newV) ->
                ReproductorAudio.setVolumen(newV.floatValue() / 100.0f));

        Button btnPantallaCompleta = new Button("⤢");
        btnPantallaCompleta.getStyleClass().add("btn-player-icon");
        btnPantallaCompleta.setTooltip(new Tooltip("Ver pantalla de reproducción"));
        btnPantallaCompleta.setOnAction(e -> {
            if (cancionActual != null) abrirPantallaReproduccionCompleta(cancionActual);
        });

        HBox volBox = new HBox(6, iconVol, sliderVol, btnPantallaCompleta);
        volBox.setMinWidth(Region.USE_PREF_SIZE);
        volBox.setPrefWidth(145);
        volBox.setMaxWidth(145);
        HBox.setHgrow(volBox, Priority.NEVER);
        volBox.setAlignment(Pos.CENTER_RIGHT);

        controles.getChildren().addAll(infoTrack, ctrlCenter, volBox);
        controles.setMinWidth(Region.USE_PREF_SIZE);
        controles.setPrefWidth(724);
        controles.setMaxWidth(724);
        HBox.setHgrow(controles, Priority.NEVER);

        lblTiempoActual = new Label("0:00");
        lblTiempoActual.getStyleClass().add("tiempo-label");
        lblTiempoTotal = new Label("0:00");
        lblTiempoTotal.getStyleClass().add("tiempo-label");
        sliderProgreso = new Slider(0, 100, 0);

        sliderProgreso.setMinWidth(260);
        sliderProgreso.setPrefWidth(440);
        sliderProgreso.setMaxWidth(Double.MAX_VALUE);
        sliderProgreso.setMinHeight(18);
        sliderProgreso.setMaxHeight(18);
        HBox.setHgrow(sliderProgreso, Priority.ALWAYS);

        sliderProgreso.getStyleClass().add("slider-progreso-player");
        sliderProgreso.setBlockIncrement(1);
        sliderProgreso.valueChangingProperty().addListener((obs, wasChanging, changing) -> {
            if (!changing && cancionActual != null) aplicarBusquedaSlider();
        });
        sliderProgreso.setOnMouseReleased(e -> {
            if (cancionActual != null) aplicarBusquedaSlider();
        });

        HBox progreso = new HBox(12, lblTiempoActual, sliderProgreso, lblTiempoTotal);
        progreso.setAlignment(Pos.CENTER);
        progreso.setMinWidth(Region.USE_PREF_SIZE);
        progreso.setPrefWidth(520);
        progreso.setMaxWidth(Double.MAX_VALUE);
        progreso.setFillHeight(true);
        HBox.setHgrow(progreso, Priority.ALWAYS);
        HBox.setHgrow(sliderProgreso, Priority.ALWAYS);

        controles.setMinWidth(Region.USE_PREF_SIZE);
        controles.setPrefWidth(730);
        controles.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(controles, Priority.ALWAYS);
        bar.setMinWidth(760);
        bar.setPrefWidth(900);
        bar.setMaxWidth(900);
        bar.setFillWidth(true);
        bar.getChildren().addAll(controles, progreso);

        HBox contenedor = new HBox(bar);
        contenedor.setAlignment(Pos.CENTER);
        contenedor.setFillHeight(true);
        return contenedor;
    }

    private void aplicarBusquedaSlider() {
        double porcentaje = Math.max(0, Math.min(100, sliderProgreso.getValue()));
        ReproductorAudio.seekToPercent(porcentaje);
        double duracionReal = ReproductorAudio.getDuracionSegundos();
        int duracionTotal = duracionReal > 0
                ? (int) Math.round(duracionReal)
                : cancionActual.getDuracionSegundos();
        tiempoSegundos = (int) Math.round(duracionTotal * porcentaje / 100.0);
        actualizarProgresoUI();
    }

    // ===============================================================
    // PANTALLAS PRINCIPALES
    // ===============================================================

    private void menuPrincipal(String mensajeOk) {
        sesionActual = null;
        mostrarBarraReproductor(false);
        Label titulo = new Label("OOPmusic");
        titulo.getStyleClass().add("titulo");

        Label sub = new Label("Tu biblioteca musical en un solo lugar.");
        sub.getStyleClass().add("subtitulo");

        boolean hayAdmin = sistema.hayAdministrador();

        Button bLogin = boton("INICIAR SESIÓN", this::login);
        Button bUsuario = boton("REGISTRAR USUARIO", this::registroUsuario);
        Button bAdmin = boton("REGISTRAR ADMINISTRADOR", this::registroAdmin, "btn-secundario");
        bAdmin.setDisable(hayAdmin);
        Button bSalir = boton("SALIR", Platform::exit, "btn-secundario");

        VBox botones = new VBox(14, bLogin, bUsuario, bAdmin, bSalir);
        botones.setMaxWidth(360);

        VBox contenido = new VBox(18, titulo, sub);
        if (!hayAdmin) {
            Label aviso = new Label("Primero debe registrar un administrador.");
            aviso.getStyleClass().add("aviso");
            contenido.getChildren().add(aviso);
        }
        if (mensajeOk != null) {
            Label ok = new Label("> " + mensajeOk);
            ok.getStyleClass().add("ok");
            contenido.getChildren().add(ok);
        }
        contenido.getChildren().add(botones);
        contenido.setAlignment(Pos.CENTER);

        mostrar(contenido);
    }

    private void registroAdmin() {
        TextField nombre = new TextField();
        TextField correo = new TextField();
        TextField usuario = new TextField();

        HBox passBox = campoContraseniaConVisibilidad("CONTRASEÑA");
        PasswordField pass = (PasswordField) passBox.getUserData();

        HBox confirmBox = campoContraseniaConVisibilidad("CONFIRMAR CONTRASEÑA");
        PasswordField confirm = (PasswordField) confirmBox.getUserData();

        Label error = etiquetaError();

        Runnable crear = () -> {
            try {
                sistema.registrarAdministrador(nombre.getText(), correo.getText(),
                        usuario.getText(), pass.getText(), confirm.getText());
                menuPrincipal("ADMINISTRADOR REGISTRADO CORRECTAMENTE.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                error.setText("! " + e.getMessage());
            }
        };

        VBox panel = panel(480,
                tituloSeccion("NUEVO ADMINISTRADOR"),
                campo("NOMBRE COMPLETO", nombre),
                campo("CORREO ELECTRÓNICO", correo),
                campo("NOMBRE DE USUARIO", usuario),
                passBox,
                confirmBox,
                error,
                filaBotones(boton("CREAR ADMINISTRADOR", crear),
                        boton("VOLVER", () -> menuPrincipal(null), "btn-secundario")));

        mostrar(centrado(panel));
    }

    private void registroUsuario() {
        if (!sistema.hayAdministrador()) {
            menuPrincipal(null);
            return;
        }

        TextField nombre = new TextField();
        DatePicker fecha = new DatePicker();
        fecha.setPromptText("AAAA-MM-DD");
        fecha.setConverter(new StringConverter<LocalDate>() {
            @Override public String toString(LocalDate d) { return d == null ? "" : d.toString(); }
            @Override public LocalDate fromString(String s) {
                try { return (s == null || s.isBlank()) ? null : LocalDate.parse(s.trim()); }
                catch (Exception e) { return null; }
            }
        });
        fecha.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> nacionalidad = new ComboBox<>(
                FXCollections.observableArrayList(SistemaMusical.getTerritoriosDisponibles()));
        nacionalidad.setPromptText("Seleccione un territorio");
        nacionalidad.setMaxWidth(Double.MAX_VALUE);
        TextField cedula = new TextField();
        TextField correo = new TextField();
        TextField usuario = new TextField();

        HBox passBox = campoContraseniaConVisibilidad("CONTRASEÑA");
        PasswordField pass = (PasswordField) passBox.getUserData();

        HBox confirmBox = campoContraseniaConVisibilidad("CONFIRMAR CONTRASEÑA");
        PasswordField confirm = (PasswordField) confirmBox.getUserData();

        final String[] avatarSeleccionado = { "" };
        Label lblAvatar = new Label("Sin imagen seleccionada");
        lblAvatar.setStyle("-fx-text-fill: #a0a0a6; -fx-font-size: 12px;");

        ImageView avatarPreview = new ImageView();
        avatarPreview.setFitWidth(60);
        avatarPreview.setFitHeight(60);
        avatarPreview.setPreserveRatio(true);
        avatarPreview.setVisible(false);
        avatarPreview.setClip(new Circle(30, 30, 30));

        Button btnSeleccionarAvatar = new Button("Seleccionar foto");
        btnSeleccionarAvatar.getStyleClass().add("btn-secundario");
        btnSeleccionarAvatar.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Seleccionar foto de perfil");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
                    new FileChooser.ExtensionFilter("Todos los archivos", "*.*")
            );
            File archivo = fileChooser.showOpenDialog(stage);
            if (archivo != null) {
                avatarSeleccionado[0] = archivo.toString();
                Image imagen = new Image(archivo.toURI().toString(), true);
                avatarPreview.setImage(imagen);
                avatarPreview.setVisible(true);
                lblAvatar.setText(archivo.getName());
                lblAvatar.setStyle("-fx-text-fill: #7dd3fc; -fx-font-size: 12px; -fx-font-weight: bold;");
            }
        });

        HBox avatarRow = new HBox(12, btnSeleccionarAvatar, avatarPreview, lblAvatar);
        avatarRow.setAlignment(Pos.CENTER_LEFT);
        Label error = etiquetaError();

        Runnable crear = () -> {
            try {
                sistema.registrarUsuario(nombre.getText(), fecha.getValue(), nacionalidad.getValue(),
                        cedula.getText(), avatarSeleccionado[0], correo.getText(), usuario.getText(),
                        pass.getText(), confirm.getText());
                menuPrincipal("USUARIO REGISTRADO CORRECTAMENTE.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                error.setText("! " + e.getMessage());
            }
        };

        GridPane grid = new GridPane();
        grid.setHgap(22);
        grid.setVgap(16);
        ColumnConstraints mitad = new ColumnConstraints();
        mitad.setPercentWidth(50);
        grid.getColumnConstraints().addAll(mitad, mitad);

        grid.add(campo("NOMBRE COMPLETO", nombre), 0, 0);
        grid.add(campo("FECHA DE NACIMIENTO", fecha), 1, 0);
        grid.add(campo("NACIONALIDAD", nacionalidad), 0, 1);
        grid.add(campo("CÉDULA / IDENTIFICACIÓN", cedula), 1, 1);
        grid.add(campo("CORREO ELECTRÓNICO", correo), 0, 2);
        grid.add(campo("NOMBRE DE USUARIO", usuario), 1, 2);
        grid.add(passBox, 0, 3);
        grid.add(confirmBox, 1, 3);

        Label lblAvatarTitulo = new Label("AVATAR (OPCIONAL)");
        lblAvatarTitulo.getStyleClass().add("subtitulo");
        VBox avatarField = new VBox(6, lblAvatarTitulo, avatarRow);
        avatarField.setMaxWidth(Double.MAX_VALUE);
        grid.add(avatarField, 0, 4, 2, 1);

        VBox panel = panel(760,
                tituloSeccion("NUEVO USUARIO"),
                grid,
                error,
                filaBotones(boton("CREAR CUENTA", crear),
                        boton("VOLVER", () -> menuPrincipal(null), "btn-secundario")));

        ScrollPane scroll = new ScrollPane(centrado(panel));
        scroll.setFitToWidth(true);
        mostrar(scroll);
    }

    private void login() {
        if (sistema.getUsuarios().isEmpty()) {
            loginManual();
            return;
        }

        Node vistaLogin = PantallaLogin.crear(
                sistema.getUsuarios(),
                usuario -> crearAvatarView(usuario.getAvatar(), usuario.getNombreCompleto()),
                this::autenticarPerfil,
                this::loginManual,
                () -> menuPrincipal(null)
        );
        mostrar(centrado(vistaLogin));
    }

    private void autenticarPerfil(Usuario usuario) {
        Dialog<Void> dialogo = new Dialog<>();
        dialogo.initStyle(StageStyle.UNDECORATED);
        dialogo.initOwner(stage);
        dialogo.setTitle("Verificación de identidad");
        dialogo.setHeaderText(null);

        PasswordField password = new PasswordField();
        password.setPromptText("Contraseña");
        password.setMaxWidth(Double.MAX_VALUE);

        Label etiquetaPassword = new Label("CONTRASEÑA DEL PERFIL");
        etiquetaPassword.getStyleClass().add("dialogo-etiqueta");

        Label icono = new Label("♫");
        icono.getStyleClass().add("dialogo-icono");
        Label tituloDialogo = new Label("Verificación de identidad");
        tituloDialogo.getStyleClass().add("dialogo-titulo");
        Label subtituloDialogo = new Label("Ingresa tu contraseña para continuar");
        subtituloDialogo.getStyleClass().add("dialogo-subtitulo");

        VBox contenido = new VBox(10, icono, tituloDialogo, subtituloDialogo,
                etiquetaPassword, password);
        contenido.getStyleClass().add("dialogo-contenido");
        contenido.setPrefWidth(360);
        dialogo.getDialogPane().setContent(contenido);
        dialogo.getDialogPane().getStyleClass().add("dialogo-identidad");
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogo.setOnShown(evento -> {
            Scene escenaDialogo = dialogo.getDialogPane().getScene();
            if (escenaDialogo != null
                    && !escenaDialogo.getStylesheets().containsAll(stage.getScene().getStylesheets())) {
                escenaDialogo.getStylesheets().addAll(stage.getScene().getStylesheets());
            }
            password.requestFocus();
        });

        Label error = etiquetaError();
        error.setWrapText(true);
        contenido.getChildren().add(error);

        Node botonAceptar = dialogo.getDialogPane().lookupButton(ButtonType.OK);
        botonAceptar.addEventFilter(javafx.event.ActionEvent.ACTION, evento -> {
            evento.consume();

            UsuarioSistema autenticado;
            try {
                autenticado = sistema.iniciarSesion(usuario.getNombreUsuario(), password.getText());
            } catch (IllegalArgumentException | IllegalStateException ex) {
                error.setText(ex.getMessage());
                password.selectAll();
                password.requestFocus();
                return;
            }

            dialogo.close();
            bienvenida(autenticado);
        });

        dialogo.showAndWait();
    }

    private void loginManual() {
        TextField usuario = new TextField();
        HBox passBox = campoContraseniaConVisibilidad("CONTRASEÑA");
        PasswordField pass = (PasswordField) passBox.getUserData();
        Label error = etiquetaError();

        Runnable entrar = () -> {
            try {
                UsuarioSistema sesion = sistema.iniciarSesion(usuario.getText(), pass.getText());
                bienvenida(sesion);
            } catch (IllegalArgumentException | IllegalStateException e) {
                error.setText("! " + e.getMessage());
            }
        };

        VBox panel = panel(460,
                tituloSeccion("ACCESO AL SISTEMA"),
                campo("NOMBRE DE USUARIO", usuario),
                passBox,
                error,
                filaBotones(boton("ENTRAR", entrar),
                        boton("VOLVER", () -> menuPrincipal(null), "btn-secundario")));

        mostrar(centrado(panel));
    }

    private void configurarPerfilUsuario(Usuario usuario) {
        TextField nombre = new TextField(usuario.getNombreCompleto());
        nombre.setPromptText("Nombre completo");
        TextField nacimiento = new TextField(usuario.getFechaNacimiento().toString());
        nacimiento.setPromptText("AAAA-MM-DD");
        ComboBox<String> nacionalidad = new ComboBox<>(
                FXCollections.observableArrayList(SistemaMusical.getTerritoriosDisponibles()));
        String territorioGuardado = usuario.getNacionalidad();
        if ("costarricense".equalsIgnoreCase(territorioGuardado)) {
            territorioGuardado = "Costa Rica";
        }
        nacionalidad.setValue(territorioGuardado);
        nacionalidad.setMaxWidth(Double.MAX_VALUE);
        TextField cedula = new TextField(usuario.getCedula());
        TextField correo = new TextField(usuario.getCorreoElectronico());
        TextField nombreUsuario = new TextField(usuario.getNombreUsuario());

        CheckBox cambiarContrasenia = new CheckBox("Cambiar contraseña");
        cambiarContrasenia.setStyle("-fx-text-fill: white;");
        PasswordField actual = new PasswordField();
        PasswordField nueva = new PasswordField();
        PasswordField confirmacion = new PasswordField();
        VBox camposContrasenia = new VBox(10, campo("CONTRASEÑA ACTUAL", actual),
                campo("NUEVA CONTRASEÑA", nueva), campo("CONFIRMAR CONTRASEÑA", confirmacion));
        camposContrasenia.visibleProperty().bind(cambiarContrasenia.selectedProperty());
        camposContrasenia.managedProperty().bind(camposContrasenia.visibleProperty());

        final String[] avatarSeleccionado = { usuario.getAvatar() == null ? "" : usuario.getAvatar() };
        ImageView preview = new ImageView();
        preview.setFitWidth(90);
        preview.setFitHeight(90);
        preview.setPreserveRatio(true);
        preview.setClip(new Circle(45, 45, 45));

        if (avatarSeleccionado[0] != null && !avatarSeleccionado[0].trim().isEmpty()) {
            File archivo = new File(avatarSeleccionado[0]);
            if (archivo.exists()) {
                preview.setImage(new Image(archivo.toURI().toString(), true));
            }
        }

        if (preview.getImage() == null) {
            String iniciales = obtenerIniciales(usuario.getNombreCompleto());
            Canvas canvas = new Canvas(90, 90);
            GraphicsContext g = canvas.getGraphicsContext2D();
            g.setFill(Color.web("#7dd3fc"));
            g.fillRoundRect(0, 0, 90, 90, 22, 22);
            g.setFill(Color.WHITE);
            g.setFont(javafx.scene.text.Font.font("System", 30));
            g.fillText(iniciales, 25, 55);
            WritableImage img = new WritableImage(90, 90);
            canvas.snapshot(null, img);
            preview.setImage(img);
        }

        Label lblAvatar = new Label("Foto actual");
        lblAvatar.setStyle("-fx-text-fill: #a0a0a6; -fx-font-size: 12px;");

        Button btnSeleccionarAvatar = new Button("Seleccionar foto");
        btnSeleccionarAvatar.getStyleClass().add("btn-secundario");
        btnSeleccionarAvatar.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Cambiar foto de perfil");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
                    new FileChooser.ExtensionFilter("Todos los archivos", "*.*")
            );
            File archivo = fileChooser.showOpenDialog(stage);
            if (archivo != null) {
                avatarSeleccionado[0] = archivo.toString();
                preview.setImage(new Image(archivo.toURI().toString(), true));
                lblAvatar.setText("Foto seleccionada");
                lblAvatar.setStyle("-fx-text-fill: #7dd3fc; -fx-font-size: 12px; -fx-font-weight: bold;");
            }
        });

        Button quitarAvatar = boton("Quitar foto", () -> {
            avatarSeleccionado[0] = "";
            preview.setImage(crearAvatarView("", nombre.getText()).getImage());
            lblAvatar.setText("Sin foto");
        }, "btn-secundario");

        Label error = etiquetaError();

        Runnable guardar = () -> {
            try {
                LocalDate fechaNacimiento = LocalDate.parse(nacimiento.getText().trim());
                boolean cambia = cambiarContrasenia.isSelected();
                if (cambia && (actual.getText().isEmpty() || nueva.getText().isEmpty()
                        || confirmacion.getText().isEmpty())) {
                    throw new IllegalArgumentException("Complete los tres campos de contraseña.");
                }
                sistema.actualizarPerfil(usuario, nombre.getText(), fechaNacimiento, nacionalidad.getValue(),
                        cedula.getText(), avatarSeleccionado[0], correo.getText(), nombreUsuario.getText(),
                        cambia ? actual.getText() : "", cambia ? nueva.getText() : "",
                        cambia ? confirmacion.getText() : "");
                bienvenida(usuario);
            } catch (java.time.format.DateTimeParseException e) {
                error.setText("! Ingrese una fecha de nacimiento válida (AAAA-MM-DD).");
            } catch (IllegalArgumentException | IllegalStateException e) {
                error.setText("! " + e.getMessage());
            }
        };

        VBox panel = panel(520,
                tituloSeccion("CONFIGURAR PERFIL"),
                campo("NOMBRE COMPLETO", nombre),
                campo("FECHA DE NACIMIENTO (AAAA-MM-DD)", nacimiento),
                campo("NACIONALIDAD", nacionalidad),
                campo("CÉDULA O IDENTIFICACIÓN", cedula),
                campo("CORREO ELECTRÓNICO", correo),
                campo("NOMBRE DE USUARIO", nombreUsuario),
                new VBox(8,
                        new Label("FOTO DE PERFIL"),
                        new HBox(12, preview, new VBox(8, btnSeleccionarAvatar, quitarAvatar), lblAvatar)),
                cambiarContrasenia,
                camposContrasenia,
                error,
                filaBotones(boton("GUARDAR CAMBIOS", guardar),
                        boton("VOLVER", () -> bienvenida(usuario), "btn-secundario")));

        ScrollPane scrollPerfil = new ScrollPane(centrado(panel));
        scrollPerfil.setFitToWidth(true);
        mostrar(scrollPerfil);
    }

    private ImageView crearAvatarView(String avatarPath, String nombreCompleto) {
        ImageView avatar = new ImageView();
        avatar.setFitWidth(74);
        avatar.setFitHeight(74);
        avatar.setPreserveRatio(true);
        avatar.setClip(new Circle(37, 37, 37));

        if (avatarPath != null && !avatarPath.trim().isEmpty()) {
            File archivo = new File(avatarPath);
            if (archivo.exists()) {
                avatar.setImage(new Image(archivo.toURI().toString(), true));
                return avatar;
            }
        }

        String iniciales = obtenerIniciales(nombreCompleto);
        Canvas canvas = new Canvas(74, 74);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#7dd3fc"));
        g.fillRoundRect(0, 0, 74, 74, 18, 18);
        g.setFill(Color.WHITE);
        g.setFont(javafx.scene.text.Font.font("System", 26));
        g.fillText(iniciales, 22, 46);
        WritableImage img = new WritableImage(74, 74);
        canvas.snapshot(null, img);
        avatar.setImage(img);
        return avatar;
    }

    private String obtenerIniciales(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "U";
        }
        String[] partes = nombre.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        for (String parte : partes) {
            if (!parte.isEmpty()) {
                initials.append(parte.charAt(0));
                if (initials.length() >= 2) {
                    break;
                }
            }
        }
        return initials.length() == 0 ? "U" : initials.toString().toUpperCase();
    }

    private void bienvenida(UsuarioSistema sesion) {
        sesionActual = sesion;
        mostrarBarraReproductor(true);
        if (sesion instanceof Usuario) {
            mostrarMisListas();
        } else {
            mostrarCatalogo();
        }
    }

    private void mostrarCatalogo() {
        UsuarioSistema sesion = sesionActual;
        if (sesion == null) return;
        Node vistaCatalogo = CatalogoView.crear(
                sesion,
                sistema.getCanciones(),
                this::configurarPerfilUsuario,
                this::reproducirDesdeCatalogo,
                this::configurarContraseniaAdministrador,
                this::mostrarListasGlobales,
                () -> {
                    sesionActual = null;
                    cancionActual = null;
                    colaReproduccion.clear();
                    detenerAlFinalizarCola = false;
                    enReproduccion = false;
                    ReproductorAudio.detener();
                    mostrarBarraReproductor(false);
                    menuPrincipal(null);
                },
                this::resolverImagenAlbum,
                this::generarImagenFallback,
                this::mostrarFormularioCancion,
                this::mostrarFormularioCancion,
                this::comprarCancion,
                this::mostrarColeccion,
                this::agregarACola,
                this::mostrarCola,
                this::mostrarTopTres,
                this::recargarSaldo
        );
        mostrar(centrado(vistaCatalogo));
    }

    // ===============================================================
    // PANTALLA DE REPRODUCCIÓN ESTILO IMAGEN ADJUNTADA
    // ===============================================================

    private void mostrarColeccion() {
        List<Cancion> cancionesCompradas;
        try {
            cancionesCompradas = sistema.listarColeccion(sesionActual);
        } catch (Exception e) {
            Alert error = new Alert(Alert.AlertType.ERROR,
                    "No se pudo consultar la colección en MySQL.", ButtonType.OK);
            error.initOwner(stage);
            error.showAndWait();
            return;
        }

        ListView<Cancion> lista = new ListView<>();
        lista.getItems().setAll(cancionesCompradas);
        lista.setPlaceholder(new Label("Todavía no has comprado canciones."));
        lista.setPrefHeight(280);
        lista.getStyleClass().add("catalogo-lista");
        lista.setCellFactory(vista -> new ListCell<>() {
            @Override
            protected void updateItem(Cancion cancion, boolean vacio) {
                super.updateItem(cancion, vacio);
                setText(vacio || cancion == null
                        ? null : cancion.getTitulo() + " — " + cancion.getArtista()
                        + " • promedio ★ " + String.format("%.1f", cancion.getCalificacion()));
            }
        });

        Button reproducir = boton("REPRODUCIR", () ->
                reproducirCancionesEnOrden(cancionesCompradas,
                        lista.getSelectionModel().getSelectedItem()));
        reproducir.disableProperty().bind(
                lista.getSelectionModel().selectedItemProperty().isNull());
        Button calificar = boton("CALIFICAR ★", () -> calificarCancion(
                lista.getSelectionModel().getSelectedItem()), "btn-secundario");
        calificar.disableProperty().bind(
                lista.getSelectionModel().selectedItemProperty().isNull());
        Button agregarCola = boton("AGREGAR A COLA", () ->
                agregarACola(lista.getSelectionModel().getSelectedItem()), "btn-secundario");
        agregarCola.disableProperty().bind(
                lista.getSelectionModel().selectedItemProperty().isNull());
        Button volver = boton("VOLVER AL CATÁLOGO", () -> bienvenida(sesionActual),
                "btn-secundario");
        Button agregarALista = boton("AGREGAR A LISTA",
                () -> agregarCancionALista(lista.getSelectionModel().getSelectedItem()), "btn-secundario");
        agregarALista.disableProperty().bind(lista.getSelectionModel().selectedItemProperty().isNull());
        Button misListas = boton("MIS LISTAS", this::mostrarMisListas, "btn-secundario");
        mostrar(centrado(panel(760, tituloSeccion("MI COLECCIÓN"), lista,
                filaBotones(reproducir, calificar, agregarCola, agregarALista),
                filaBotones(misListas, boton("COLA", this::mostrarCola, "btn-secundario"), volver))));
    }

    private void mostrarMisListas() {
        try {
            FilteredList<ListaGuardada> listasFiltradas = new FilteredList<>(
                    FXCollections.observableArrayList(sistema.listarListasPersonales(sesionActual)));
            TextField busqueda = new TextField();
            busqueda.setPromptText("Buscar listas por nombre");
            busqueda.textProperty().addListener((observable, anterior, texto) -> {
                String termino = texto == null ? "" : texto.trim().toLowerCase(java.util.Locale.ROOT);
                listasFiltradas.setPredicate(lista ->
                        lista.nombre().toLowerCase(java.util.Locale.ROOT).contains(termino));
            });
            ListView<ListaGuardada> listas = new ListView<>(listasFiltradas);
            listas.setPlaceholder(new Label("Todavía no has creado listas."));
            listas.setPrefHeight(260);
            listas.getStyleClass().add("catalogo-lista");

            Button abrir = boton("ABRIR LISTA",
                    () -> mostrarContenidoLista(listas.getSelectionModel().getSelectedItem()));
            abrir.disableProperty().bind(listas.getSelectionModel().selectedItemProperty().isNull());
            Button crear = boton("CREAR LISTA", this::crearListaPersonal, "btn-secundario");
            Button coleccion = boton("MI COLECCIÓN", this::mostrarColeccion, "btn-secundario");
            Button catalogo = boton("CATÁLOGO", this::mostrarCatalogo, "btn-secundario");

            mostrar(centrado(panel(760, tituloSeccion("MIS LISTAS DE REPRODUCCIÓN"),
                    busqueda, listas,
                    filaBotones(abrir, crear, coleccion, catalogo))));
        } catch (Exception e) {
            mostrarMensajeLista(Alert.AlertType.ERROR, "No se pudieron consultar las listas.");
        }
    }

    private void mostrarListasGlobales() {
        try {
            FilteredList<ListaGuardada> listasFiltradas = new FilteredList<>(
                    FXCollections.observableArrayList(sistema.listarTodasLasListas(sesionActual)));
            TextField busqueda = new TextField();
            busqueda.setPromptText("Buscar listas por nombre");
            busqueda.textProperty().addListener((observable, anterior, texto) -> {
                String termino = texto == null ? "" : texto.trim().toLowerCase(java.util.Locale.ROOT);
                listasFiltradas.setPredicate(lista ->
                        lista.nombre().toLowerCase(java.util.Locale.ROOT).contains(termino));
            });
            ListView<ListaGuardada> listas = new ListView<>(listasFiltradas);
            listas.setPlaceholder(new Label("Todavía no hay listas de usuarios."));
            listas.setPrefHeight(300);
            listas.getStyleClass().add("catalogo-lista");
            Button abrir = boton("ABRIR Y REPRODUCIR LISTA",
                    () -> mostrarContenidoLista(listas.getSelectionModel().getSelectedItem()));
            abrir.disableProperty().bind(listas.getSelectionModel().selectedItemProperty().isNull());
            Button volver = boton("VOLVER", () -> bienvenida(sesionActual), "btn-secundario");
            mostrar(centrado(panel(760, tituloSeccion("LISTAS DE TODOS LOS USUARIOS"),
                    busqueda, listas, filaBotones(abrir, volver))));
        } catch (Exception e) {
            mostrarMensajeLista(Alert.AlertType.ERROR, "No se pudieron consultar las listas de usuarios.");
        }
    }

    private void configurarContraseniaAdministrador() {
        PasswordField actual = new PasswordField();
        PasswordField nueva = new PasswordField();
        PasswordField confirmacion = new PasswordField();
        Label error = etiquetaError();
        Runnable guardar = () -> {
            try {
                sistema.actualizarContraseniaAdministrador(
                        sesionActual, actual.getText(), nueva.getText(), confirmacion.getText());
                bienvenida(sesionActual);
                mostrarMensajeLista(Alert.AlertType.INFORMATION, "Contraseña actualizada.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                error.setText("! " + e.getMessage());
            }
        };
        mostrar(centrado(panel(520,
                tituloSeccion("CAMBIAR CONTRASEÑA DEL ADMINISTRADOR"),
                campo("CONTRASEÑA ACTUAL", actual),
                campo("NUEVA CONTRASEÑA", nueva),
                campo("CONFIRMAR NUEVA CONTRASEÑA", confirmacion),
                error,
                filaBotones(boton("GUARDAR", guardar),
                        boton("VOLVER", () -> bienvenida(sesionActual), "btn-secundario")))));
    }

    private void crearListaPersonal() {
        TextInputDialog dialogo = new TextInputDialog();
        dialogo.initOwner(stage);
        dialogo.setTitle("Crear lista");
        dialogo.setHeaderText("Escribe el nombre de la lista");
        dialogo.showAndWait().ifPresent(nombre -> {
            try {
                sistema.crearListaPersonal(sesionActual, nombre);
                mostrarMisListas();
            } catch (IllegalArgumentException | IllegalStateException e) {
                mostrarMensajeLista(Alert.AlertType.WARNING, e.getMessage());
            } catch (Exception e) {
                mostrarMensajeLista(Alert.AlertType.ERROR, "No se pudo guardar la lista.");
            }
        });
    }

    private void agregarCancionALista(Cancion cancion) {
        try {
            List<ListaGuardada> listas = sistema.listarListasPersonales(sesionActual);
            if (listas.isEmpty()) {
                mostrarMensajeLista(Alert.AlertType.INFORMATION, "Primero crea una lista.");
                mostrarMisListas();
                return;
            }

            ChoiceDialog<ListaGuardada> dialogo = new ChoiceDialog<>(listas.get(0), listas);
            dialogo.initOwner(stage);
            dialogo.setTitle("Agregar a lista");
            dialogo.setHeaderText(cancion.getTitulo());
            dialogo.setContentText("Selecciona una lista");
            java.util.Optional<ListaGuardada> seleccion = dialogo.showAndWait();
            if (seleccion.isEmpty()) {
                return;
            }

            sistema.agregarCancionALista(sesionActual, seleccion.get().id(), cancion);
            mostrarMensajeLista(Alert.AlertType.INFORMATION, "Canción agregada a la lista.");
        } catch (IllegalStateException e) {
            mostrarMensajeLista(Alert.AlertType.WARNING, e.getMessage());
        } catch (Exception e) {
            mostrarMensajeLista(Alert.AlertType.ERROR, "No se pudo agregar la canción.");
        }
    }

    private void mostrarContenidoLista(ListaGuardada lista) {
        try {
            ListView<Cancion> contenido = new ListView<>();
            contenido.getItems().setAll(sistema.listarCancionesDeLista(sesionActual, lista.id()));
            contenido.setPlaceholder(new Label("La lista todavía no tiene canciones."));
            contenido.setPrefHeight(260);
            contenido.getStyleClass().add("catalogo-lista");
            Button reproducir = boton("REPRODUCIR SELECCIONADA",
                    () -> reproducirCancionesEnOrden(contenido.getItems(),
                            contenido.getSelectionModel().getSelectedItem()));
            reproducir.disableProperty().bind(contenido.getSelectionModel().selectedItemProperty().isNull());
            Button agregarCola = boton("AGREGAR A COLA", () ->
                    agregarACola(contenido.getSelectionModel().getSelectedItem()), "btn-secundario");
            agregarCola.disableProperty().bind(
                    contenido.getSelectionModel().selectedItemProperty().isNull());
            Button agregarListaCola = boton("AGREGAR LISTA A COLA", () -> {
                colaReproduccion.addAll(contenido.getItems());
                mostrarContenidoLista(lista);
            }, "btn-secundario");
            Button volver = boton("VOLVER", () -> {
                if (sesionActual instanceof modelo.Administrador) mostrarListasGlobales();
                else mostrarMisListas();
            }, "btn-secundario");

            mostrar(centrado(panel(760, tituloSeccion(lista.nombre() + " • "
                            + lista.nombreUsuario() + " • ★ "
                            + String.format("%.1f", lista.calificacion())), contenido,
                    filaBotones(reproducir, agregarCola, agregarListaCola),
                    filaBotones(boton("COLA", this::mostrarCola, "btn-secundario"), volver))));
        } catch (Exception e) {
            mostrarMensajeLista(Alert.AlertType.ERROR, "No se pudo abrir la lista.");
        }
    }

    private void mostrarMensajeLista(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.initOwner(stage);
        alerta.showAndWait();
    }

    private void comprarCancion(Cancion cancion) {
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea comprar \"" + cancion.getTitulo() + "\"?",
                ButtonType.OK, ButtonType.CANCEL);
        confirmar.initOwner(stage);
        confirmar.setHeaderText("Confirmar compra");

        if (confirmar.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            java.math.BigDecimal saldoNuevo = sistema.comprarCancion(sesionActual, cancion);
            Alert exito = new Alert(Alert.AlertType.INFORMATION,
                    "Saldo disponible: $" + saldoNuevo.toPlainString(), ButtonType.OK);
            exito.initOwner(stage);
            exito.setHeaderText("Canción comprada");
            exito.showAndWait();
        } catch (IllegalStateException e) {
            Alert aviso = new Alert(Alert.AlertType.WARNING, e.getMessage(), ButtonType.OK);
            aviso.initOwner(stage);
            aviso.setHeaderText("No se pudo completar la compra");
            aviso.showAndWait();
        } catch (Exception e) {
            Alert error = new Alert(Alert.AlertType.ERROR,
                    "No se pudo completar la compra en MySQL.", ButtonType.OK);
            error.initOwner(stage);
            error.setHeaderText("Error al guardar");
            error.showAndWait();
        }
    }

    private void recargarSaldo() {
        ChoiceDialog<String> dialogo = new ChoiceDialog<>(
                "$5.00", List.of("$5.00", "$10.00", "$20.00"));
        dialogo.initOwner(stage);
        dialogo.setTitle("Recargar saldo");
        dialogo.setHeaderText("Recarga simulada");
        dialogo.setContentText("Seleccione un monto:");
        dialogo.showAndWait().ifPresent(seleccion -> {
            try {
                BigDecimal monto = new BigDecimal(seleccion.substring(1));
                BigDecimal saldo = sistema.recargarSaldo(sesionActual, monto);
                mostrarMensajeLista(Alert.AlertType.INFORMATION,
                        "Recarga aplicada. Saldo disponible: $" + saldo.toPlainString());
            } catch (IllegalArgumentException | IllegalStateException e) {
                mostrarMensajeLista(Alert.AlertType.WARNING, e.getMessage());
            }
        });
    }

    private void calificarCancion(Cancion cancion) {
        if (cancion == null) return;
        TextInputDialog dialogo = new TextInputDialog("5.0");
        dialogo.initOwner(stage);
        dialogo.setTitle("Calificar canción");
        dialogo.setHeaderText(cancion.getTitulo());
        dialogo.setContentText("Ingrese de 0.0 a 5.0 (máximo un decimal):");
        dialogo.showAndWait().ifPresent(valor -> {
            try {
                double calificacion = Double.parseDouble(valor.trim().replace(',', '.'));
                double promedio = sistema.calificarCancion(sesionActual, cancion, calificacion);
                mostrarMensajeLista(Alert.AlertType.INFORMATION,
                        "Calificación guardada. Promedio global: " + String.format("%.2f", promedio));
                mostrarColeccion();
            } catch (IllegalArgumentException | IllegalStateException e) {
                mostrarMensajeLista(Alert.AlertType.WARNING, e.getMessage());
            }
        });
    }

    private void mostrarTopTres() {
        try {
            ListView<String> resultados = new ListView<>();
            List<String> lineas = sistema.listarTopTres().stream().map(ranking -> {
                String valor = ranking.categoria().equals("Mejor calificadas")
                        ? String.format("promedio %.2f ★ (%d calificaciones)", ranking.promedio(), ranking.total())
                        : ranking.total() + (ranking.categoria().equals("Más incluidas en listas")
                        ? " inclusiones en listas" : " compras");
                return ranking.categoria() + " • " + ranking.titulo() + " — "
                        + ranking.detalle() + " • " + valor;
            }).toList();
            resultados.getItems().setAll(lineas);
            resultados.setPlaceholder(new Label("Todavía no hay datos para los Top 3."));
            resultados.setPrefHeight(300);
            resultados.getStyleClass().add("catalogo-lista");
            mostrar(centrado(panel(760, tituloSeccion("TOP 3 DE CANCIONES"),
                    new Label("Más compradas, mejor calificadas y más incluidas en listas"), resultados,
                    boton("VOLVER", () -> bienvenida(sesionActual), "btn-secundario"))));
        } catch (Exception e) {
            mostrarMensajeLista(Alert.AlertType.ERROR, "No se pudieron consultar los Top 3.");
        }
    }

    private void agregarACola(Cancion cancion) {
        if (cancion == null) return;
        colaReproduccion.addLast(cancion);
        mostrarMensajeLista(Alert.AlertType.INFORMATION,
                "\"" + cancion.getTitulo() + "\" se agregó al final de la cola.");
    }

    private void mostrarCola() {
        ListView<Cancion> lista = new ListView<>();
        lista.getItems().setAll(colaReproduccion);
        lista.setPlaceholder(new Label("La cola está vacía."));
        lista.setPrefHeight(300);
        lista.getStyleClass().add("catalogo-lista");
        Button reproducirSiguiente = boton("REPRODUCIR SIGUIENTE", this::siguienteCancion);
        reproducirSiguiente.setDisable(colaReproduccion.isEmpty());
        Button limpiar = boton("VACIAR COLA", () -> {
            colaReproduccion.clear();
            mostrarCola();
        }, "btn-secundario");
        Button volver = boton("VOLVER", () -> bienvenida(sesionActual), "btn-secundario");
        mostrar(centrado(panel(760, tituloSeccion("COLA DE REPRODUCCIÓN"), lista,
                filaBotones(reproducirSiguiente, limpiar, volver))));
    }

    private void mostrarFormularioCancion() {
        mostrarFormularioCancion(null);
    }

    private void mostrarFormularioCancion(Cancion original) {
        boolean editando = original != null;
        File archivo = editando ? new File(original.getRutaAudio()) : seleccionarArchivoMp3();
        if (archivo == null) {
            return;
        }

        TextField titulo = new TextField();
        TextField genero = new TextField();
        TextField artista = new TextField();
        ComboBox<String> tipoArtista = new ComboBox<>();
        tipoArtista.getItems().addAll("Solista", "Banda");
        tipoArtista.setValue("Solista");
        TextField compositor = new TextField();
        DatePicker lanzamiento = new DatePicker();
        TextField album = new TextField();
        TextField precio = new TextField();
        precio.setPromptText("Ejemplo 1.99");

        if (editando) {
            titulo.setText(original.getTitulo());
            genero.setText(original.getGenero());
            artista.setText(original.getArtista());
            tipoArtista.setValue(original.getTipoArtista());
            compositor.setText(original.getCompositor());
            lanzamiento.setValue(LocalDate.parse(original.getFechaLanzamiento()));
            if (original.getAlbum() != null) {
                album.setText(original.getAlbum().getNombre());
            }
            precio.setText(java.math.BigDecimal.valueOf(original.getPrecio())
                    .stripTrailingZeros().toPlainString());
        }

        GridPane formulario = new GridPane();
        formulario.setHgap(12);
        formulario.setVgap(8);
        formulario.addRow(0, new Label("Archivo"), new Label(archivo.getName()));
        formulario.addRow(1, new Label("Título"), titulo);
        formulario.addRow(2, new Label("Género"), genero);
        formulario.addRow(3, new Label("Artista"), artista);
        formulario.addRow(4, new Label("Tipo de artista"), tipoArtista);
        formulario.addRow(5, new Label("Compositor"), compositor);
        formulario.addRow(6, new Label("Fecha de lanzamiento"), lanzamiento);
        formulario.addRow(7, new Label("Álbum (opcional)"), album);
        formulario.addRow(8, new Label("Precio en dólares"), precio);

        Button elegirCaratula = new Button("Seleccionar imagen...");
        Label nombreCaratula = new Label("Sin carátula");
        nombreCaratula.setWrapText(true);
        final File[] caratulaSeleccionada = {null};
        Album albumOriginal = editando ? original.getAlbum() : null;
        String rutaOriginal = albumOriginal == null ? "" : albumOriginal.getCaratula();
        if (rutaOriginal != null && !rutaOriginal.isBlank()) {
            nombreCaratula.setText("Carátula actual");
        }
        elegirCaratula.setOnAction(evento -> {
            FileChooser selectorCaratula = new FileChooser();
            selectorCaratula.setTitle("Seleccionar carátula");
            selectorCaratula.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg"));
            File imagen = selectorCaratula.showOpenDialog(elegirCaratula.getScene().getWindow());
            if (imagen != null) {
                caratulaSeleccionada[0] = imagen;
                nombreCaratula.setText(imagen.getName());
            }
        });
        Button quitarCaratula = new Button("Quitar");
        quitarCaratula.disableProperty().bind(nombreCaratula.textProperty().isEqualTo("Sin carátula"));
        quitarCaratula.setOnAction(evento -> {
            caratulaSeleccionada[0] = null;
            nombreCaratula.setText("Sin carátula");
        });
        VBox campoCaratula = new VBox(6, new HBox(6, elegirCaratula, quitarCaratula), nombreCaratula);
        formulario.addRow(9, new Label("Carátula (opcional)"), campoCaratula);

        Label mensaje = new Label();
        mensaje.setWrapText(true);
        mensaje.setStyle("-fx-text-fill: #ef4444;");
        formulario.add(mensaje, 0, 10, 2, 1);

        Dialog<Void> dialogo = new Dialog<>();
        dialogo.initOwner(stage);
        dialogo.setTitle(editando ? "Editar canción" : "Agregar canción");
        dialogo.getDialogPane().setContent(formulario);

        ButtonType guardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(guardar, ButtonType.CANCEL);
        dialogo.getDialogPane().lookupButton(guardar)
                .addEventFilter(javafx.event.ActionEvent.ACTION, evento -> {
                    evento.consume();

                    if (titulo.getText().isBlank() || genero.getText().isBlank()
                            || artista.getText().isBlank() || compositor.getText().isBlank()
                            || lanzamiento.getValue() == null) {
                        mensaje.setText("Complete los datos obligatorios.");
                        return;
                    }

                    String precioIngresado = precio.getText().trim().replace(',', '.');
                    if (!precioIngresado.matches("\\d{1,8}(\\.\\d{1,2})?")) {
                        mensaje.setText("Ingrese un precio válido con hasta dos decimales.");
                        return;
                    }

                    File caratula = caratulaSeleccionada[0];
                    String rutaConservada = "Carátula actual".equals(nombreCaratula.getText())
                            ? rutaOriginal : "";
                    String nombreAlbum = album.getText().trim();
                    if (nombreAlbum.isEmpty() && (caratula != null || !rutaConservada.isBlank())) {
                        nombreAlbum = titulo.getText().trim();
                    }
                    Album albumCancion = nombreAlbum.isEmpty()
                            ? null : new Album(nombreAlbum, rutaConservada);

                    if (editando) {
                        Cancion modificada = new Cancion(
                                titulo.getText().trim(), genero.getText().trim(),
                                artista.getText().trim(), tipoArtista.getValue(),
                                compositor.getText().trim(), lanzamiento.getValue().toString(),
                                albumCancion, original.getCalificacion(), Double.parseDouble(precioIngresado),
                                original.getDuracionSegundos(), original.getRutaAudio()
                        );
                        try {
                            sistema.editarCancion(sesionActual, original, modificada,
                                    caratula == null ? null : caratula.toPath());
                            dialogo.close();
                            bienvenida(sesionActual);
                        } catch (IllegalArgumentException | IllegalStateException e) {
                            mensaje.setText(e.getMessage());
                        } catch (Exception e) {
                            mensaje.setText("No se pudo actualizar la canción.");
                            e.printStackTrace();
                        }
                        return;
                    }
                    Node botonGuardar = dialogo.getDialogPane().lookupButton(guardar);
                    botonGuardar.setDisable(true);
                    formulario.setDisable(true);
                    mensaje.setText("Leyendo la duración del MP3...");

                    Media audio;
                    MediaPlayer lector;
                    try {
                        audio = new Media(archivo.toURI().toString());
                        lector = new MediaPlayer(audio);
                    } catch (MediaException e) {
                        botonGuardar.setDisable(false);
                        formulario.setDisable(false);
                        mensaje.setText("No se pudo abrir el archivo MP3.");
                        return;
                    }

                    PauseTransition espera = new PauseTransition(Duration.seconds(10));
                    Runnable liberarLector = () -> {
                        espera.stop();
                        dialogo.setOnHidden(null);
                        audio.setOnError(null);
                        lector.setOnError(null);
                        lector.setOnReady(null);
                        lector.dispose();
                    };

                    Runnable informarError = () -> {
                        liberarLector.run();
                        botonGuardar.setDisable(false);
                        formulario.setDisable(false);
                        mensaje.setText("No se pudo leer la duración del MP3.");
                    };

                    dialogo.setOnHidden(eventoCierre -> liberarLector.run());
                    espera.setOnFinished(eventoEspera -> informarError.run());
                    audio.setOnError(informarError);
                    lector.setOnError(informarError);
                    lector.setOnReady(() -> {
                        double segundos = lector.getTotalDuration().toSeconds();
                        liberarLector.run();

                        try {
                            if (!Double.isFinite(segundos) || segundos < 0.5
                                    || segundos > Integer.MAX_VALUE) {
                                mensaje.setText("No se pudo determinar la duración del MP3.");
                                return;
                            }

                            Cancion cancion = new Cancion(
                                    titulo.getText().trim(), genero.getText().trim(),
                                    artista.getText().trim(), tipoArtista.getValue(),
                                    compositor.getText().trim(), lanzamiento.getValue().toString(),
                                    albumCancion, 0.0, Double.parseDouble(precioIngresado),
                                    (int) Math.round(segundos), ""
                            );

                            sistema.importarCancion(sesionActual, cancion, archivo.toPath(),
                                    caratula == null ? null : caratula.toPath());
                            dialogo.setResult(null);
                            dialogo.close();
                            bienvenida(sesionActual);
                        } catch (IllegalArgumentException | IllegalStateException e) {
                            mensaje.setText(e.getMessage());
                        } catch (Exception e) {
                            mensaje.setText("No se pudo guardar la canción.");
                            e.printStackTrace();
                        } finally {
                            botonGuardar.setDisable(false);
                            formulario.setDisable(false);
                        }
                    });
                    espera.playFromStart();
                });

        dialogo.showAndWait();
    }

    private File seleccionarArchivoMp3() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Seleccionar archivo MP3");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos MP3", "*.mp3"));
        return selector.showOpenDialog(stage);
    }

    private void abrirPantallaReproduccionCompleta(Cancion cancion) {
        mostrar(PantallaReproduccion.crear(
                cancion,
                () -> {
                    if (sesionActual != null) bienvenida(sesionActual);
                    else menuPrincipal(null);
                },
                () -> { anteriorCancion(); abrirPantallaReproduccionCompleta(cancionActual); },
                this::togglePlayPause,
                () -> { siguienteCancion(); abrirPantallaReproduccionCompleta(cancionActual); },
                () -> enReproduccion
        ));
    }

    private Image resolverImagenAlbum(Cancion cancion) {
        return CaratulasAlbum.resolver(cancion);
    }

    private Image generarImagenFallback(String titulo) {
        Canvas canvas = new Canvas(52, 52);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#7dd3fc"));
        g.fillRoundRect(0, 0, 52, 52, 14, 14);
        g.setFill(Color.web("#071217"));
        g.setFont(javafx.scene.text.Font.font("System", javafx.scene.text.FontWeight.BOLD, 20));
        String iniciales = obtenerIniciales(titulo);
        g.fillText(iniciales, 14, 32);
        WritableImage img = new WritableImage(52, 52);
        canvas.snapshot(null, img);
        return img;
    }

    // ===============================================================
    // LÓGICA DE REPRODUCCIÓN REAL Y CONTRASEÑAS VISIBLES
    // ===============================================================

    private void reproducirCancion(Cancion c) {
        if (c == null) return;
        int limiteSegundos = 0;
        if (sesionActual instanceof Usuario) {
            try {
                if (!sistema.estaComprada(sesionActual, c)) {
                    limiteSegundos = 30;
                }
            } catch (Exception e) {
                mostrarMensajeLista(Alert.AlertType.ERROR,
                        "No se pudo verificar la compra de la canción.");
                return;
            }
        }

        cancionActual = c;
        enReproduccion = true;
        tiempoSegundos = 0;
        ReproductorAudio.reproducirAudio(c.getRutaAudio(), limiteSegundos);
        if (ReproductorAudio.getUltimoError() != null) {
            enReproduccion = false;
            Alert alerta = new Alert(Alert.AlertType.WARNING, ReproductorAudio.getUltimoError(), ButtonType.OK);
            alerta.setHeaderText("No se pudo iniciar la reproducción");
            alerta.show();
        } else {
            try {
                sistema.registrarReproduccion(c);
            } catch (IllegalStateException e) {
                mostrarMensajeLista(Alert.AlertType.WARNING, e.getMessage());
            }
        }
        actualizarTextosPlayer();
        actualizarProgresoUI();
    }

    private void reproducirCancionesEnOrden(List<Cancion> canciones, Cancion seleccionada) {
        if (seleccionada == null) return;
        int indice = canciones.indexOf(seleccionada);
        if (indice < 0) {
            reproducirCancion(seleccionada);
            return;
        }
        colaReproduccion.clear();
        detenerAlFinalizarCola = true;
        for (int i = indice + 1; i < canciones.size(); i++) {
            colaReproduccion.addLast(canciones.get(i));
        }
        reproducirCancion(seleccionada);
    }

    private void reproducirDesdeCatalogo(Cancion cancion) {
        colaReproduccion.clear();
        detenerAlFinalizarCola = false;
        reproducirCancion(cancion);
    }

    private void togglePlayPause() {
        if (cancionActual == null) {
            List<Cancion> canciones = sistema.getCanciones();
            if (!canciones.isEmpty()) {
                reproducirCancion(canciones.get(0));
            }
            return;
        }

        enReproduccion = !enReproduccion;
        if (enReproduccion) {
            ReproductorAudio.reanudar();
        } else {
            ReproductorAudio.pausar();
        }
        actualizarTextosPlayer();
    }

    private void anteriorCancion() {
        List<Cancion> canciones = sistema.getCanciones();
        if (canciones.isEmpty() || cancionActual == null) return;
        int idx = canciones.indexOf(cancionActual);
        int prevIdx = (idx - 1 + canciones.size()) % canciones.size();
        Cancion siguiente = canciones.get(prevIdx);
        reproducirCancion(siguiente);
    }

    private void siguienteCancion() {
        if (!colaReproduccion.isEmpty()) {
            reproducirCancion(colaReproduccion.removeFirst());
            return;
        }
        if (detenerAlFinalizarCola) {
            detenerAlFinalizarCola = false;
            enReproduccion = false;
            ReproductorAudio.detener();
            actualizarTextosPlayer();
            actualizarProgresoUI();
            return;
        }
        List<Cancion> canciones = sistema.getCanciones();
        if (canciones.isEmpty() || cancionActual == null) return;
        int idx = canciones.indexOf(cancionActual);
        int nextIdx = (idx + 1) % canciones.size();
        Cancion siguiente = canciones.get(nextIdx);
        reproducirCancion(siguiente);
    }

    private void actualizarTextosPlayer() {
        if (cancionActual != null) {
            lblTrackBottom.setText(cancionActual.getTitulo());
            lblArtistBottom.setText(cancionActual.getArtista());
        }
        String symbol = enReproduccion ? "⏸" : "▶";
        if (btnPlayPauseBottom != null) btnPlayPauseBottom.setText(symbol);
    }

    /** Campo de Contraseña con opción de clave visible (Ojo 👁). */
    private HBox campoContraseniaConVisibilidad(String etiqueta) {
        Label l = new Label(etiqueta);
        l.getStyleClass().add("subtitulo");

        PasswordField pf = new PasswordField();
        pf.setPromptText("••••••••");
        HBox.setHgrow(pf, Priority.ALWAYS);

        TextField tf = new TextField();
        tf.setManaged(false);
        tf.setVisible(false);
        HBox.setHgrow(tf, Priority.ALWAYS);

        // Sincronizar contenidos entre PasswordField y TextField
        pf.textProperty().bindBidirectional(tf.textProperty());

        Button btnVer = new Button("👁");
        btnVer.getStyleClass().add("btn-secundario");
        btnVer.setStyle("-fx-padding: 6 12; -fx-font-size: 14px;");
        btnVer.setTooltip(new Tooltip("Ver / Ocultar clave"));

        btnVer.setOnAction(e -> {
            if (pf.isVisible()) {
                pf.setVisible(false);
                pf.setManaged(false);
                tf.setVisible(true);
                tf.setManaged(true);
                btnVer.setText("🔒");
            } else {
                tf.setVisible(false);
                tf.setManaged(false);
                pf.setVisible(true);
                pf.setManaged(true);
                btnVer.setText("👁");
            }
        });

        HBox inputRow = new HBox(8, pf, tf, btnVer);
        inputRow.setAlignment(Pos.CENTER_LEFT);

        VBox container = new VBox(4, l, inputRow);
        HBox resBox = new HBox(container);
        HBox.setHgrow(container, Priority.ALWAYS);
        resBox.setUserData(pf); // guarda referencia al campo
        return resBox;
    }

    // ===============================================================
    // HELPERS UI
    // ===============================================================

    private void mostrarBarraReproductor(boolean visible) {
        if (barInferior == null) {
            return;
        }
        barInferior.setVisible(visible);
        barInferior.setManaged(visible);
    }

    private void mostrar(Node nodo) {
        pantalla.getChildren().setAll(nodo);
        FadeTransition fade = new FadeTransition(Duration.millis(250), nodo);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private StackPane centrado(Node nodo) {
        StackPane p = new StackPane(nodo);
        p.setPadding(new Insets(20));
        return p;
    }

    private VBox panel(double ancho, Node... hijos) {
        VBox p = new VBox(16, hijos);
        p.getStyleClass().add("tarjeta");
        p.setMaxWidth(ancho);
        p.setMaxHeight(Region.USE_PREF_SIZE);
        return p;
    }

    private VBox campo(String etiqueta, Control control) {
        Label l = new Label(etiqueta);
        l.getStyleClass().add("subtitulo");
        control.setMaxWidth(Double.MAX_VALUE);
        return new VBox(4, l, control);
    }

    private Label tituloSeccion(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("titulo-seccion");
        return l;
    }

    private Label etiquetaError() {
        Label l = new Label();
        l.setStyle("-fx-text-fill: #ff453a; -fx-font-weight: bold;");
        l.setWrapText(true);
        return l;
    }

    private HBox filaBotones(Button... botones) {
        HBox fila = new HBox(12, botones);
        fila.setAlignment(Pos.CENTER_LEFT);
        return fila;
    }

    private Button boton(String texto, Runnable accion, String... clasesExtra) {
        Button b = new Button(texto);
        b.getStyleClass().addAll(clasesExtra);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> accion.run());
        return b;
    }

    private void dibujarRejilla(Canvas c) {
        double w = c.getWidth();
        double h = c.getHeight();
        GraphicsContext g = c.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);
        g.setStroke(Color.rgb(255, 255, 255, 0.02));
        g.setLineWidth(1);
        for (double x = 0; x < w; x += 50) g.strokeLine(x, 0, x, h);
        for (double y = 0; y < h; y += 50) g.strokeLine(0, y, w, y);
    }
}
