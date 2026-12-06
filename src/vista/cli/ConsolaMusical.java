package vista.cli;

import cr.ac.ucenfotec.dl.daos.DAOEstadisticas.Ranking;
import cr.ac.ucenfotec.dl.daos.DAOListaReproduccion.ListaGuardada;
import javafx.application.Platform;
import modelo.Administrador;
import modelo.Album;
import modelo.Cancion;
import modelo.Usuario;
import modelo.UsuarioSistema;
import servicio.SistemaMusical;
import vista.javafx.ReproductorAudio;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Interfaz de línea de comandos para los mismos servicios y reglas de negocio. */
public final class ConsolaMusical {
    private final SistemaMusical sistema;
    private final Scanner entrada = new Scanner(System.in);
    private final Queue<Cancion> cola = new ArrayDeque<>();
    private UsuarioSistema sesion;
    private boolean javafxIniciado;

    public ConsolaMusical(SistemaMusical sistema) {
        this.sistema = sistema;
    }

    public void ejecutar() {
        try {
            while (true) {
                if (!sistema.hayAdministrador()) {
                    if (!registrarAdministradorInicial()) return;
                    continue;
                }
                if (sesion == null) {
                    if (!menuPublico()) return;
                } else if (!menuSesion()) {
                    return;
                }
            }
        } finally {
            if (javafxIniciado) {
                Platform.exit();
            }
        }
    }

    private boolean registrarAdministradorInicial() {
        System.out.println("\nNo hay administrador. Debe registrar uno antes de continuar.");
        if (!confirmar("¿Registrar administrador ahora? (s/n): ")) return false;
        try {
            Administrador administrador = sistema.registrarAdministrador(
                    pedir("Nombre completo: "),
                    pedir("Correo electrónico: "),
                    pedir("Nombre de usuario: "),
                    pedir("Contraseña: "),
                    pedir("Confirmar contraseña: "));
            System.out.println("Administrador registrado: " + administrador.getNombreUsuario());
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e);
        }
        return true;
    }

    private boolean menuPublico() {
        System.out.println("\n=== OOPmusic ===");
        System.out.println("1. Iniciar sesión");
        System.out.println("2. Registrar usuario");
        System.out.println("0. Salir");
        switch (pedir("Opción: ")) {
            case "1" -> iniciarSesion();
            case "2" -> registrarUsuario();
            case "0" -> { return false; }
            default -> System.out.println("Opción no válida.");
        }
        return true;
    }

    private boolean menuSesion() {
        System.out.println("\n=== Sesión: " + sesion.getNombreUsuario()
                + (sesion instanceof Administrador ? " (administrador)" : " (usuario)") + " ===");
        System.out.println("1. Buscar y reproducir canciones");
        System.out.println("2. Listas de reproducción");
        System.out.println("3. Ver Top 3");
        System.out.println("4. Ver y reproducir cola");
        if (sesion instanceof Usuario) {
            System.out.println("5. Mi colección y calificaciones");
            System.out.println("6. Recargar saldo");
        } else {
            System.out.println("5. Agregar canción al catálogo");
        }
        System.out.println("7. Cambiar contraseña");
        System.out.println("0. Cerrar sesión");
        String opcion = pedir("Opción: ");
        try {
            switch (opcion) {
                case "1" -> buscarCanciones();
                case "2" -> gestionarListas();
                case "3" -> mostrarTopTres();
                case "4" -> mostrarCola();
                case "5" -> {
                    if (sesion instanceof Usuario) mostrarColeccion();
                    else agregarCancion();
                }
                case "6" -> {
                    if (sesion instanceof Usuario) recargarSaldo();
                    else System.out.println("Opción no válida.");
                }
                case "7" -> cambiarContrasenia();
                case "0" -> { sesion = null; }
                default -> System.out.println("Opción no válida.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e);
        } catch (Exception e) {
            System.out.println("No se pudo completar la operación: " + e.getMessage());
        }
        return true;
    }

    private void iniciarSesion() {
        try {
            sesion = sistema.iniciarSesion(pedir("Usuario: "), pedir("Contraseña: "));
            System.out.println("Bienvenido(a), " + sesion.getNombreCompleto() + ".");
            if (sesion instanceof Usuario) {
                System.out.println("Tus listas de reproducción:");
                List<ListaGuardada> listas = sistema.listarListasPersonales(sesion);
                if (listas.isEmpty()) System.out.println("(aún no tienes listas)");
                else listas.forEach(System.out::println);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e);
        } catch (Exception e) {
            System.out.println("No se pudieron cargar las listas: " + e.getMessage());
        }
    }

    private void registrarUsuario() {
        try {
            System.out.println("Territorios disponibles: "
                    + String.join(", ", SistemaMusical.getTerritoriosDisponibles()));
            sistema.registrarUsuario(
                    pedir("Nombre completo: "),
                    LocalDate.parse(pedir("Fecha de nacimiento (AAAA-MM-DD): ")),
                    pedir("Territorio: "),
                    pedir("Cédula/identificación: "),
                    pedir("Avatar (ruta opcional, Enter para omitir): "),
                    pedir("Correo electrónico: "),
                    pedir("Nombre de usuario: "),
                    pedir("Contraseña: "),
                    pedir("Confirmar contraseña: "));
            System.out.println("Cuenta creada. Saldo inicial: $4.99.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e);
        }
    }

    private void buscarCanciones() throws Exception {
        String termino = pedir("Buscar por nombre, género o artista (Enter para todo): ")
                .toLowerCase(Locale.ROOT);
        List<Cancion> coincidencias = sistema.getCanciones().stream()
                .filter(c -> termino.isBlank()
                        || c.getTitulo().toLowerCase(Locale.ROOT).contains(termino)
                        || c.getGenero().toLowerCase(Locale.ROOT).contains(termino)
                        || c.getArtista().toLowerCase(Locale.ROOT).contains(termino))
                .toList();
        Cancion cancion = seleccionar(coincidencias, "Canciones");
        if (cancion == null) return;

        System.out.printf("%s | %s | %s | ★ %.1f | $%.2f%n",
                cancion.getTitulo(), cancion.getGenero(), cancion.getArtista(),
                cancion.getCalificacion(), cancion.getPrecio());
        if (sesion instanceof Usuario) {
            System.out.println("Saldo: $" + sistema.obtenerSaldo(sesion).toPlainString());
        }
        System.out.println("1. Reproducir");
        if (sesion instanceof Usuario) System.out.println("2. Comprar");
        System.out.println("3. Agregar a cola");
        if (sesion instanceof Usuario) System.out.println("4. Calificar (si ya fue comprada)");
        String opcion = pedir("Opción: ");
        switch (opcion) {
            case "1" -> reproducir(cancion);
            case "2" -> {
                if (sesion instanceof Usuario) {
                    BigDecimal saldo = sistema.comprarCancion(sesion, cancion);
                    System.out.println("Compra realizada. Saldo: $" + saldo.toPlainString());
                }
            }
            case "3" -> { cola.add(cancion); System.out.println("Agregada a la cola."); }
            case "4" -> { if (sesion instanceof Usuario) calificar(cancion); }
            default -> System.out.println("Opción no válida.");
        }
    }

    private void mostrarColeccion() throws Exception {
        Cancion cancion = seleccionar(sistema.listarColeccion(sesion), "Mi colección");
        if (cancion == null) return;
        System.out.printf("%s | ★ %.1f%n", cancion, cancion.getCalificacion());
        System.out.println("1. Reproducir");
        System.out.println("2. Calificar");
        System.out.println("3. Agregar a una lista");
        System.out.println("4. Agregar a la cola");
        switch (pedir("Opción: ")) {
            case "1" -> reproducir(cancion);
            case "2" -> calificar(cancion);
            case "3" -> agregarCancionALista(cancion);
            case "4" -> { cola.add(cancion); System.out.println("Agregada a la cola."); }
            default -> System.out.println("Opción no válida.");
        }
    }

    private void gestionarListas() throws Exception {
        List<ListaGuardada> disponibles = sesion instanceof Administrador
                ? sistema.listarTodasLasListas(sesion)
                : sistema.listarListasPersonales(sesion);
        String termino = pedir("Buscar listas por nombre (Enter para todas): ")
                .toLowerCase(Locale.ROOT);
        List<ListaGuardada> encontradas = disponibles.stream()
                .filter(l -> termino.isBlank()
                        || l.nombre().toLowerCase(Locale.ROOT).contains(termino))
                .toList();
        if (sesion instanceof Usuario) {
            boolean crear = encontradas.isEmpty()
                    ? confirmar("No hay listas coincidentes. ¿Crear una? (s/n): ")
                    : confirmar("¿Crear una lista nueva? (s/n): ");
            if (crear) {
                sistema.crearListaPersonal(sesion, pedir("Nombre de la nueva lista: "));
                disponibles = sistema.listarListasPersonales(sesion);
                encontradas = disponibles;
            } else if (encontradas.isEmpty()) {
                return;
            }
        }
        ListaGuardada lista = seleccionar(encontradas, "Listas");
        if (lista == null) return;
        List<Cancion> canciones = sistema.listarCancionesDeLista(sesion, lista.id());
        System.out.printf("%s | Propietario: %s | Calificación: %.1f%n",
                lista.nombre(), lista.nombreUsuario(), lista.calificacion());
        canciones.forEach(System.out::println);
        System.out.println("1. Reproducir lista");
        System.out.println("2. Agregar lista a la cola");
        if (sesion instanceof Usuario) System.out.println("3. Agregar canción comprada");
        switch (pedir("Opción: ")) {
            case "1" -> canciones.forEach(this::reproducir);
            case "2" -> { cola.addAll(canciones); System.out.println("Lista agregada a la cola."); }
            case "3" -> {
                if (sesion instanceof Usuario) {
                    Cancion cancion = seleccionar(sistema.listarColeccion(sesion), "Mi colección");
                    if (cancion != null) sistema.agregarCancionALista(sesion, lista.id(), cancion);
                }
            }
            default -> System.out.println("Opción no válida.");
        }
    }

    private void agregarCancionALista(Cancion cancion) throws Exception {
        List<ListaGuardada> listas = sistema.listarListasPersonales(sesion);
        if (listas.isEmpty()) {
            if (!confirmar("No tienes listas. ¿Crear una? (s/n): ")) return;
            sistema.crearListaPersonal(sesion, pedir("Nombre de la lista: "));
            listas = sistema.listarListasPersonales(sesion);
        }
        ListaGuardada lista = seleccionar(listas, "Listas");
        if (lista != null) {
            sistema.agregarCancionALista(sesion, lista.id(), cancion);
            System.out.println("Canción agregada.");
        }
    }

    private void calificar(Cancion cancion) {
        try {
            if (!sistema.estaComprada(sesion, cancion)) {
                System.out.println("Debe comprar la canción antes de calificarla.");
                return;
            }
            double valor = Double.parseDouble(pedir("Calificación de 0.0 a 5.0: ").replace(',', '.'));
            System.out.printf("Promedio actualizado: %.1f%n",
                    sistema.calificarCancion(sesion, cancion, valor));
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e);
        } catch (Exception e) {
            System.out.println("No se pudo guardar la calificación: " + e.getMessage());
        }
    }

    private void mostrarTopTres() throws Exception {
        for (Ranking ranking : sistema.listarTopTres()) {
            String valor = ranking.categoria().equals("Mejor calificadas")
                    ? String.format("promedio %.1f (%d votos)", ranking.promedio(), ranking.total())
                    : ranking.total() + (ranking.categoria().equals("Más incluidas en listas")
                    ? " inclusiones en listas" : " compras");
            System.out.println(ranking.categoria() + ": " + ranking.titulo()
                    + " — " + ranking.detalle() + " | " + valor);
        }
    }

    private void mostrarCola() {
        if (cola.isEmpty()) {
            System.out.println("La cola está vacía.");
            return;
        }
        int posicion = 1;
        for (Cancion cancion : cola) System.out.println((posicion++) + ". " + cancion);
        if (confirmar("¿Reproducir la cola completa? (s/n): ")) {
            while (!cola.isEmpty()) reproducir(cola.poll());
        }
    }

    private void recargarSaldo() {
        try {
            System.out.println("1. $5.00   2. $10.00   3. $20.00");
            BigDecimal monto = switch (pedir("Monto: ")) {
                case "1" -> new BigDecimal("5.00");
                case "2" -> new BigDecimal("10.00");
                case "3" -> new BigDecimal("20.00");
                default -> throw new IllegalArgumentException("Seleccione $5, $10 o $20.");
            };
            System.out.println("Nuevo saldo: $" + sistema.recargarSaldo(sesion, monto).toPlainString());
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e);
        }
    }

    private void cambiarContrasenia() {
        try {
            String actual = pedir("Contraseña actual: ");
            String nueva = pedir("Nueva contraseña: ");
            String confirmacion = pedir("Confirmar nueva contraseña: ");
            if (sesion instanceof Administrador) {
                sistema.actualizarContraseniaAdministrador(sesion, actual, nueva, confirmacion);
            } else {
                Usuario usuario = (Usuario) sesion;
                sistema.actualizarPerfil(usuario, usuario.getNombreCompleto(),
                        usuario.getFechaNacimiento(), usuario.getNacionalidad(), usuario.getCedula(),
                        usuario.getAvatar(), usuario.getCorreoElectronico(), usuario.getNombreUsuario(),
                        actual, nueva, confirmacion);
            }
            System.out.println("Contraseña actualizada.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e);
        }
    }

    private void agregarCancion() {
        try {
            String titulo = pedir("Título: ");
            String genero = pedir("Género: ");
            String artista = pedir("Artista: ");
            String tipoArtista = pedir("Tipo de artista (solista/banda): ");
            String compositor = pedir("Compositor: ");
            String fecha = pedir("Fecha de lanzamiento (AAAA-MM-DD): ");
            String nombreAlbum = pedir("Álbum (Enter si es single): ");
            String precio = pedir("Precio: ");
            int duracion = Integer.parseInt(pedir("Duración en segundos: "));
            Path archivo = Path.of(pedir("Ruta al archivo MP3: "));
            Album album = nombreAlbum.isBlank() ? null : new Album(nombreAlbum, "");
            Cancion cancion = new Cancion(titulo, genero, artista, tipoArtista, compositor,
                    fecha, album, 0, Double.parseDouble(precio.replace(',', '.')),
                    duracion, archivo.toString());
            sistema.importarCancion(sesion, cancion, archivo);
            System.out.println("Canción agregada al catálogo.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e);
        } catch (Exception e) {
            System.out.println("No se pudo importar la canción: " + e.getMessage());
        }
    }

    private void reproducir(Cancion cancion) {
        int limite = 0;
        try {
            if (sesion instanceof Usuario && !sistema.estaComprada(sesion, cancion)) {
                limite = 30;
            }
            iniciarJavaFx();
            CountDownLatch inicio = new CountDownLatch(1);
            int limiteFinal = limite;
            Platform.runLater(() -> {
                ReproductorAudio.reproducirAudio(cancion.getRutaAudio(), limiteFinal);
                inicio.countDown();
            });
            if (!inicio.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("El reproductor no pudo iniciar.");
            }
            if (ReproductorAudio.getUltimoError() != null) {
                throw new IllegalStateException(ReproductorAudio.getUltimoError());
            }
            sistema.registrarReproduccion(cancion);
            System.out.println("Reproduciendo " + cancion
                    + (limite == 0 ? "" : " (muestra aleatoria de 30 segundos)") + "...");
            while (!ReproductorAudio.isFinalizada()
                    && ReproductorAudio.getUltimoError() == null) {
                Thread.sleep(200);
            }
            if (ReproductorAudio.getUltimoError() != null) {
                System.out.println("Error de reproducción: " + ReproductorAudio.getUltimoError());
                ReproductorAudio.limpiarError();
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Reproducción interrumpida.");
        } catch (Exception e) {
            System.out.println("No se pudo reproducir la canción: " + e.getMessage());
        }
    }

    private void iniciarJavaFx() throws InterruptedException {
        if (javafxIniciado) return;
        CountDownLatch inicio = new CountDownLatch(1);
        Platform.startup(inicio::countDown);
        if (!inicio.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("No se pudo iniciar el reproductor de audio.");
        }
        javafxIniciado = true;
    }

    private <T> T seleccionar(List<T> elementos, String nombre) {
        if (elementos.isEmpty()) {
            System.out.println("No hay elementos en " + nombre.toLowerCase(Locale.ROOT) + ".");
            return null;
        }
        for (int i = 0; i < elementos.size(); i++) {
            System.out.println((i + 1) + ". " + elementos.get(i));
        }
        try {
            int indice = Integer.parseInt(pedir("Número (0 para volver): "));
            if (indice == 0) return null;
            if (indice < 1 || indice > elementos.size()) {
                System.out.println("Selección fuera de rango.");
                return null;
            }
            return elementos.get(indice - 1);
        } catch (NumberFormatException e) {
            System.out.println("Ingrese un número válido.");
            return null;
        }
    }

    private String pedir(String mensaje) {
        System.out.print(mensaje);
        return entrada.nextLine().trim();
    }

    private boolean confirmar(String mensaje) {
        return pedir(mensaje).equalsIgnoreCase("s");
    }

    private void mostrarError(RuntimeException error) {
        System.out.println("Error: " + error.getMessage());
    }
}
