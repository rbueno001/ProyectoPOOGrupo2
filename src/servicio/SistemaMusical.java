package servicio;

import cr.ac.ucenfotec.dl.daos.DAOAdministrador;
import cr.ac.ucenfotec.dl.daos.DAOCancion;
import cr.ac.ucenfotec.dl.daos.DAOCompra;
import cr.ac.ucenfotec.dl.daos.DAOEstadisticas;
import cr.ac.ucenfotec.dl.daos.DAOListaReproduccion;
import cr.ac.ucenfotec.dl.daos.DAOListaReproduccion.ListaGuardada;
import cr.ac.ucenfotec.dl.daos.DAOUsuario;
import excepciones.CedulaDuplicadaException;
import excepciones.CalificacionInvalidaException;
import excepciones.TerritorioNoDisponibleException;
import modelo.Administrador;
import modelo.Album;
import modelo.Cancion;
import modelo.ListaReproduccion;
import modelo.Usuario;
import modelo.UsuarioSistema;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.Locale;
import java.util.UUID;

/**
 * Backend del sistema: guarda los datos y contiene TODAS las reglas de negocio.
 * No sabe nada de Swing, JavaFX ni consola: cualquier interfaz (vista) la usa igual.
 *
 * Convencion de errores:
 *  - IllegalArgumentException: el dato ingresado es invalido (la vista muestra e.getMessage()).
 *  - IllegalStateException: la operacion no se puede hacer en el estado actual
 *    (por ejemplo, registrar usuarios sin administrador).
 */
public class SistemaMusical {
    private static final List<String> TERRITORIOS_DISPONIBLES = List.of(
            "Belice", "Costa Rica", "El Salvador", "Estados Unidos", "Guatemala",
            "Honduras", "México", "Nicaragua", "Panamá");

    // Atributos
    private Administrador administrador;
    private final ArrayList<Usuario> usuarios;
    private final ArrayList<Album> albumes;
    private final ArrayList<Cancion> canciones;
    private final ArrayList<ListaReproduccion> listasReproduccion;

    // Constructor
    public SistemaMusical() {
        this.usuarios = new ArrayList<>();
        this.albumes = new ArrayList<>();
        this.canciones = new ArrayList<>();
        this.listasReproduccion = new ArrayList<>();

        try {
            this.administrador = new DAOAdministrador().buscarAdministrador();
            this.usuarios.addAll(new DAOUsuario().listarUsuarios());
        } catch (Exception e) {
            throw new IllegalStateException("No se pudieron cargar las cuentas desde MySQL.", e);
        }
    }

    // ---------------------------------------------------------------
    // Consultas (vistas de solo lectura, la GUI no puede modificar las listas directamente)
    // ---------------------------------------------------------------
    public boolean hayAdministrador() {
        return administrador != null;
    }

    public Administrador getAdministrador() {
        return administrador;
    }

    public List<Usuario> getUsuarios() {
        return Collections.unmodifiableList(usuarios);
    }

    public List<Album> getAlbumes() {
        return Collections.unmodifiableList(albumes);
    }

    public List<Cancion> getCanciones() {
        return Collections.unmodifiableList(canciones);
    }

    public List<ListaReproduccion> getListasReproduccion() {
        return Collections.unmodifiableList(listasReproduccion);
    }

    public static List<String> getTerritoriosDisponibles() {
        return TERRITORIOS_DISPONIBLES;
    }

    // ---------------------------------------------------------------
    // Administrador y usuarios
    // ---------------------------------------------------------------
    public Administrador registrarAdministrador(String nombreCompleto, String correoElectronico,
                                                String nombreUsuario, String contrasenia,
                                                String confirmarContrasenia) {
        if (administrador != null) {
            throw new IllegalStateException("Ya existe un administrador registrado.");
        }

        requerido(nombreCompleto, "el nombre completo del administrador");
        requerido(correoElectronico, "el correo electrónico del administrador");
        requerido(nombreUsuario, "el nombre de usuario del administrador");
        validarContrasenia(contrasenia, confirmarContrasenia);

        try {
            String hash = generarHashContrasenia(contrasenia);
            Administrador nuevo = new Administrador(nombreCompleto, correoElectronico,
                    nombreUsuario, hash);

            DAOAdministrador daoAdministrador = new DAOAdministrador();
            daoAdministrador.insertarAdministrador(nuevo, hash);

            administrador = nuevo;
            return administrador;
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo guardar el administrador en MySQL.", e);
        }
    }

    public Usuario registrarUsuario(String nombreCompleto, LocalDate fechaNacimiento,
                                    String nacionalidad, String cedula, String avatar,
                                    String correoElectronico, String nombreUsuario,
                                    String contrasenia, String confirmarContrasenia) {
        if (administrador == null) {
            throw new IllegalStateException("Primero debe registrar un administrador.");
        }

        requerido(nombreCompleto, "el nombre completo del usuario");

        if (fechaNacimiento == null) {
            throw new IllegalArgumentException("Debe ingresar la fecha de nacimiento del usuario.");
        }

        requerido(nacionalidad, "la nacionalidad del usuario");
        if (!TERRITORIOS_DISPONIBLES.contains(nacionalidad.trim())) {
            throw new TerritorioNoDisponibleException(nacionalidad);
        }
        requerido(cedula, "la cédula o el número de identificación del usuario");
        requerido(correoElectronico, "el correo electrónico del usuario");
        requerido(nombreUsuario, "el nombre de usuario");
        validarContrasenia(contrasenia, confirmarContrasenia);

        // El avatar es opcional
        String avatarFinal = (avatar == null) ? "" : avatar;

        Usuario nuevo = new Usuario(nombreCompleto, fechaNacimiento, nacionalidad, cedula,
                avatarFinal, correoElectronico, nombreUsuario, contrasenia);

        if (!nuevo.esMayorDeEdad()) {
            throw new IllegalArgumentException("El usuario debe ser mayor de edad para registrarse.");
        }

        nuevo.setCedula(cedula);
        DAOUsuario daoUsuario = new DAOUsuario();

        boolean cedulaRegistrada;
        try {
            cedulaRegistrada = daoUsuario.existePorCedula(nuevo.getCedula());
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo consultar la cédula en MySQL.", e);
        }

        if (cedulaRegistrada) {
            throw new CedulaDuplicadaException();
        }

        try {
            String hash = generarHashContrasenia(contrasenia);
            nuevo.setContrasenia(hash);
            daoUsuario.insertarUsuario(nuevo, hash);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo guardar el usuario en MySQL.", e);
        }

        usuarios.add(nuevo);
        return nuevo;
    }

    /**
     * Devuelve el administrador o usuario que coincida con las credenciales.
     * Para saber que tipo es: {@code resultado instanceof Administrador}.
     */
    public UsuarioSistema iniciarSesion(String nombreUsuario, String contrasenia) {
        if (administrador == null) {
            throw new IllegalStateException("Primero debe registrar un administrador.");
        }

        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar su nombre de usuario.");
        }

        if (contrasenia == null || contrasenia.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar su contraseña.");
        }

        if (administrador.getNombreUsuario().equals(nombreUsuario)
                && verificarContrasenia(contrasenia, administrador.getContrasenia())) {
            return administrador;
        }

        for (Usuario usuario : usuarios) {
            if (usuario.getNombreUsuario().equals(nombreUsuario)
                    && verificarContrasenia(contrasenia, usuario.getContrasenia())) {
                return usuario;
            }
        }

        throw new IllegalArgumentException("Nombre de usuario y/o contraseña incorrectos.");
    }

    // ---------------------------------------------------------------
    // Catalogo musical
    // ---------------------------------------------------------------
    public void agregarAlbum(Album album) {
        albumes.add(album);
    }

    /** Agrega la cancion al catalogo y tambien a la lista de canciones de su album. */
    public void agregarCancion(Cancion cancion) {
        canciones.add(cancion);

        Album album = cancion.getAlbum();
        if (album != null && !album.getCanciones().contains(cancion)) {
            album.getCanciones().add(cancion);
        }
    }

    public void cargarCancionesGuardadas() throws Exception {
        for (Cancion cancion : new DAOCancion().listarCanciones()) {
            boolean yaEstaEnCatalogo = canciones.stream()
                    .anyMatch(cancionExistente ->
                            cancion.getRutaAudio().equals(cancionExistente.getRutaAudio()));

            if (!yaEstaEnCatalogo) {
                agregarCancion(cancion);
            }
        }
    }

    public void importarCancion(UsuarioSistema sesion, Cancion cancion, Path archivo)
            throws Exception {
        importarCancion(sesion, cancion, archivo, null);
    }

    public void importarCancion(UsuarioSistema sesion, Cancion cancion, Path archivo, Path caratula)
            throws Exception {
        if (administrador == null || sesion != administrador) {
            throw new IllegalStateException("Solo el administrador puede agregar canciones.");
        }

        if (archivo == null || !Files.isRegularFile(archivo)
                || !archivo.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".mp3")) {
            throw new IllegalArgumentException("Seleccione un archivo MP3 válido.");
        }

        Album album = cancion.getAlbum();
        Path destinoCaratula = prepararDestinoCaratula(album, caratula);

        Path destinoAudio = Path.of("datos", "audio", UUID.randomUUID() + ".mp3");
        String rutaAnterior = cancion.getRutaAudio();
        String caratulaAnterior = album == null ? null : album.getCaratula();

        try {
            Files.createDirectories(destinoAudio.getParent());
            Files.copy(archivo, destinoAudio);
            cancion.setRutaAudio(destinoAudio.toString().replace('\\', '/'));

            if (destinoCaratula != null) {
                copiarCaratula(album, caratula, destinoCaratula);
            }

            new DAOCancion().insertarCancion(cancion);
        } catch (Exception error) {
            cancion.setRutaAudio(rutaAnterior);
            if (destinoCaratula != null) {
                album.setCaratula(caratulaAnterior);
                borrarArchivoImportado(destinoCaratula, error);
            }
            borrarArchivoImportado(destinoAudio, error);
            throw error;
        }

        agregarCancion(cancion);
    }

    public void editarCancion(UsuarioSistema sesion, Cancion original, Cancion modificada, Path caratula)
            throws Exception {
        if (administrador == null || sesion != administrador) {
            throw new IllegalStateException("Solo el administrador puede editar canciones.");
        }

        int indice = canciones.indexOf(original);
        if (indice < 0 || !original.getRutaAudio().equals(modificada.getRutaAudio())) {
            throw new IllegalArgumentException("Seleccione una canción del catálogo.");
        }

        Album albumNuevo = modificada.getAlbum();
        Path destinoCaratula = prepararDestinoCaratula(albumNuevo, caratula);
        String rutaAnterior = albumNuevo == null ? null : albumNuevo.getCaratula();
        try {
            if (destinoCaratula != null) {
                copiarCaratula(albumNuevo, caratula, destinoCaratula);
            }
            new DAOCancion().actualizarCancion(modificada);
        } catch (Exception error) {
            if (destinoCaratula != null) {
                albumNuevo.setCaratula(rutaAnterior);
                borrarArchivoImportado(destinoCaratula, error);
            }
            throw error;
        }

        canciones.set(indice, modificada);
        Album albumAnterior = original.getAlbum();
        if (albumAnterior != null) {
            albumAnterior.getCanciones().remove(original);
        }
        if (albumNuevo != null) {
            albumNuevo.getCanciones().add(modificada);
        }
    }

    private Path prepararDestinoCaratula(Album album, Path caratula) {
        if (caratula == null) {
            return null;
        }
        String nombre = caratula.getFileName().toString().toLowerCase(Locale.ROOT);
        if (album == null || !Files.isRegularFile(caratula)
                || !(nombre.endsWith(".png") || nombre.endsWith(".jpg") || nombre.endsWith(".jpeg"))) {
            throw new IllegalArgumentException("Seleccione una carátula PNG o JPG válida.");
        }
        String extension = nombre.substring(nombre.lastIndexOf('.'));
        return Path.of("datos", "caratulas", UUID.randomUUID() + extension);
    }

    private void copiarCaratula(Album album, Path caratula, Path destino) throws IOException {
        Files.createDirectories(destino.getParent());
        Files.copy(caratula, destino);
        album.setCaratula(destino.toString().replace('\\', '/'));
    }

    private void borrarArchivoImportado(Path archivo, Exception error) {
        try {
            Files.deleteIfExists(archivo);
        } catch (IOException errorAlBorrar) {
            error.addSuppressed(errorAlBorrar);
        }
    }

    public java.math.BigDecimal comprarCancion(UsuarioSistema sesion, Cancion cancion)
            throws Exception {
        if (!(sesion instanceof Usuario usuario) || !usuarios.contains(usuario)) {
            throw new IllegalStateException("Solo los usuarios pueden comprar canciones.");
        }
        validarCancionDelCatalogo(cancion);

        return new DAOCompra().comprarCancion(usuario.getNombreUsuario(), cancion.getRutaAudio());
    }

    public java.math.BigDecimal obtenerSaldo(UsuarioSistema sesion) {
        Usuario usuario = usuarioActivo(sesion, "consultar su saldo");
        try {
            return new DAOCompra().obtenerSaldo(usuario.getNombreUsuario());
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo consultar el saldo en MySQL.", e);
        }
    }

    public java.math.BigDecimal recargarSaldo(UsuarioSistema sesion, java.math.BigDecimal monto) {
        Usuario usuario = usuarioActivo(sesion, "recargar su saldo");
        if (monto == null || !(monto.compareTo(new java.math.BigDecimal("5.00")) == 0
                || monto.compareTo(new java.math.BigDecimal("10.00")) == 0
                || monto.compareTo(new java.math.BigDecimal("20.00")) == 0)) {
            throw new IllegalArgumentException("Seleccione una recarga de $5, $10 o $20.");
        }
        try {
            return new DAOCompra().recargarSaldo(usuario.getNombreUsuario(), monto);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo recargar el saldo en MySQL.", e);
        }
    }

    public boolean estaComprada(UsuarioSistema sesion, Cancion cancion) throws Exception {
        Usuario usuario = usuarioActivo(sesion, "consultar sus compras");
        validarCancionDelCatalogo(cancion);
        return new DAOCompra().estaComprada(usuario.getNombreUsuario(), cancion.getRutaAudio());
    }

    public double calificarCancion(UsuarioSistema sesion, Cancion cancion, double calificacion) {
        Usuario usuario = usuarioActivo(sesion, "calificar canciones");
        validarCancionDelCatalogo(cancion);
        if (!Double.isFinite(calificacion) || calificacion < 0 || calificacion > 5
                || Math.abs(calificacion * 10 - Math.rint(calificacion * 10)) > 1e-8) {
            throw new CalificacionInvalidaException();
        }
        try {
            double promedio = new DAOEstadisticas().calificar(
                    usuario.getNombreUsuario(), cancion.getRutaAudio(), calificacion);
            cancion.setCalificacion(promedio);
            return promedio;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo guardar la calificación en MySQL.", e);
        }
    }

    public void registrarReproduccion(Cancion cancion) {
        validarCancionDelCatalogo(cancion);
        try {
            new DAOEstadisticas().registrarReproduccion(cancion.getRutaAudio());
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo registrar la reproducción en MySQL.", e);
        }
    }

    public List<DAOEstadisticas.Ranking> listarTopTres() throws Exception {
        return new DAOEstadisticas().topTres();
    }

    private Usuario usuarioActivo(UsuarioSistema sesion, String operacion) {
        if (!(sesion instanceof Usuario usuario) || !usuarios.contains(usuario)) {
            throw new IllegalStateException("Inicie sesión como usuario para " + operacion + ".");
        }
        return usuario;
    }

    private void validarCancionDelCatalogo(Cancion cancion) {
        if (cancion == null || !canciones.contains(cancion)) {
            throw new IllegalArgumentException("Seleccione una canción del catálogo.");
        }
    }

    public List<Cancion> listarColeccion(UsuarioSistema sesion) throws Exception {
        if (!(sesion instanceof Usuario usuario) || !usuarios.contains(usuario)) {
            throw new IllegalStateException("Solo los usuarios pueden consultar su colección.");
        }

        Set<String> rutas = new DAOCompra().listarRutasCompradas(usuario.getNombreUsuario());
        return canciones.stream()
                .filter(cancion -> rutas.contains(cancion.getRutaAudio()))
                .toList();
    }

    public List<ListaGuardada> listarListasPersonales(UsuarioSistema sesion) throws Exception {
        return new DAOListaReproduccion().listar(nombreUsuarioDeListas(sesion));
    }

    public List<ListaGuardada> listarTodasLasListas(UsuarioSistema sesion) throws Exception {
        validarAdministrador(sesion, "consultar listas de reproducción");
        return new DAOListaReproduccion().listarTodas();
    }

    public void crearListaPersonal(UsuarioSistema sesion, String nombre) throws Exception {
        String nombreUsuario = nombreUsuarioDeListas(sesion);
        requerido(nombre, "el nombre de la lista");

        String nombreLista = nombre.trim();
        if (nombreLista.codePointCount(0, nombreLista.length()) > 100) {
            throw new IllegalArgumentException("El nombre de la lista admite hasta 100 caracteres.");
        }

        new DAOListaReproduccion().crear(nombreUsuario, nombreLista);
    }

    public void agregarCancionALista(UsuarioSistema sesion, int idLista, Cancion cancion)
            throws Exception {
        validarCancionDelCatalogo(cancion);
        new DAOListaReproduccion().agregarCancion(
                nombreUsuarioDeListas(sesion), idLista, cancion.getRutaAudio());
    }

    public List<Cancion> listarCancionesDeLista(UsuarioSistema sesion, int idLista)
            throws Exception {
        DAOListaReproduccion dao = new DAOListaReproduccion();
        List<String> rutas;
        if (sesion == administrador && administrador != null) {
            rutas = dao.listarRutasPorId(idLista);
        } else {
            rutas = dao.listarRutas(nombreUsuarioDeListas(sesion), idLista);
        }
        return canciones.stream()
                .filter(cancion -> rutas.contains(cancion.getRutaAudio()))
                .toList();
    }

    public void actualizarContraseniaAdministrador(UsuarioSistema sesion,
                                                    String contraseniaActual,
                                                    String contraseniaNueva,
                                                    String confirmacion) {
        validarAdministrador(sesion, "cambiar su contraseña");
        requerido(contraseniaActual, "la contraseña actual");
        if (!verificarContrasenia(contraseniaActual, administrador.getContrasenia())) {
            throw new IllegalArgumentException("La contraseña actual es incorrecta.");
        }
        validarContrasenia(contraseniaNueva, confirmacion);
        if (contraseniaNueva.equals(contraseniaActual)) {
            throw new IllegalArgumentException("La contraseña nueva debe ser distinta de la actual.");
        }
        try {
            String hash = generarHashContrasenia(contraseniaNueva);
            new DAOAdministrador().actualizarContrasenia(
                    administrador.getNombreUsuario(), administrador.getContrasenia(), hash);
            administrador.setContrasenia(hash);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo actualizar la contraseña del administrador.", e);
        }
    }

    private void validarAdministrador(UsuarioSistema sesion, String operacion) {
        if (administrador == null || sesion != administrador) {
            throw new IllegalStateException("Solo el administrador puede " + operacion + ".");
        }
    }

    private String nombreUsuarioDeListas(UsuarioSistema sesion) {
        if (!(sesion instanceof Usuario usuario) || !usuarios.contains(usuario)) {
            throw new IllegalStateException("Inicie sesión como usuario para usar sus listas.");
        }
        return usuario.getNombreUsuario();
    }

    public void agregarListaReproduccion(ListaReproduccion lista) {
        listasReproduccion.add(lista);
    }

    // ---------------------------------------------------------------
    // Validaciones internas
    // ---------------------------------------------------------------
    private void requerido(String valor, String descripcionCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar " + descripcionCampo + ".");
        }
    }

    private void validarContrasenia(String contrasenia, String confirmacion) {
        if (!UsuarioSistema.esContraseniaValida(contrasenia)) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener entre 8 y 12 caracteres, y al menos\n"
                            + "una mayúscula, una minúscula, un número y un carácter especial.");
        }

        if (!contrasenia.equals(confirmacion)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden.\nInténtelo nuevamente.");
        }
    }

    private String generarHashContrasenia(String contrasenia) throws GeneralSecurityException {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);

        int iteraciones = 600_000;
        byte[] hash = calcularHashContrasenia(contrasenia, sal, iteraciones);
        Base64.Encoder codificador = Base64.getEncoder();

        return iteraciones + "$" + codificador.encodeToString(sal)
                + "$" + codificador.encodeToString(hash);
    }

    private boolean verificarContrasenia(String contrasenia, String hashGuardado) {
        if (hashGuardado == null) {
            throw new IllegalStateException("Falta la contraseña guardada.");
        }

        String[] partes = hashGuardado.split("\\$", -1);
        if (partes.length != 3) {
            throw new IllegalStateException("La contraseña guardada tiene un formato inválido.");
        }

        try {
            int iteraciones = Integer.parseInt(partes[0]);
            Base64.Decoder decodificador = Base64.getDecoder();
            byte[] sal = decodificador.decode(partes[1]);
            byte[] hashEsperado = decodificador.decode(partes[2]);
            byte[] hashCalculado = calcularHashContrasenia(contrasenia, sal, iteraciones);

            return MessageDigest.isEqual(hashEsperado, hashCalculado);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalStateException("No se pudo verificar la contraseña guardada.", e);
        }
    }

    private byte[] calcularHashContrasenia(String contrasenia, byte[] sal, int iteraciones)
            throws GeneralSecurityException {
        PBEKeySpec especificacion = new PBEKeySpec(
                contrasenia.toCharArray(), sal, iteraciones, 256);

        try {
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return fabrica.generateSecret(especificacion).getEncoded();
        } finally {
            especificacion.clearPassword();
        }
    }

    public void actualizarPerfil(Usuario usuario, String nombreCompleto, String avatar) {
        requerido(nombreCompleto, "el nombre completo");

        String nombreFinal = nombreCompleto.trim();
        String avatarFinal = avatar == null ? "" : avatar;

        try {
            new DAOUsuario().actualizarPerfil(usuario, nombreFinal, avatarFinal);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudieron guardar los cambios del perfil en MySQL.", e);
        }

        usuario.setNombreCompleto(nombreFinal);
        usuario.setAvatar(avatarFinal);
    }

    public void actualizarPerfil(Usuario usuario, String nombreCompleto, LocalDate nacimiento,
                                  String nacionalidad, String cedula, String avatar, String correo,
                                  String nombreUsuario, String contraseniaActual,
                                  String contraseniaNueva, String confirmacion) {
        if (!usuarios.contains(usuario)) {
            throw new IllegalStateException("Debe iniciar sesión para editar su perfil.");
        }

        requerido(nombreUsuario, "el nombre de usuario");
        String nombreUsuarioFinal = nombreUsuario.trim();
        if (administrador != null && administrador.getNombreUsuario().equalsIgnoreCase(nombreUsuarioFinal)) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está en uso.");
        }

        Usuario editado = new Usuario(nombreCompleto, nacimiento, nacionalidad, cedula, avatar,
                correo, nombreUsuarioFinal, usuario.getContrasenia());
        if (!TERRITORIOS_DISPONIBLES.contains(editado.getNacionalidad())) {
            throw new TerritorioNoDisponibleException(editado.getNacionalidad());
        }
        if (!editado.esMayorDeEdad()) {
            throw new IllegalArgumentException("El usuario debe ser mayor de edad.");
        }

        boolean cambiaContrasenia = !contraseniaActual.isEmpty()
                || !contraseniaNueva.isEmpty() || !confirmacion.isEmpty();
        if (cambiaContrasenia) {
            if (!verificarContrasenia(contraseniaActual, usuario.getContrasenia())) {
                throw new IllegalArgumentException("La contraseña actual es incorrecta.");
            }
            validarContrasenia(contraseniaNueva, confirmacion);
            if (contraseniaNueva.equals(contraseniaActual)) {
                throw new IllegalArgumentException("La contraseña nueva debe ser distinta de la actual.");
            }
            try {
                editado.setContrasenia(generarHashContrasenia(contraseniaNueva));
            } catch (GeneralSecurityException e) {
                throw new IllegalStateException("No se pudo preparar la nueva contraseña.", e);
            }
        }

        DAOUsuario daoUsuario = new DAOUsuario();
        try {
            if (daoUsuario.existePorCedula(editado.getCedula(), usuario.getNombreUsuario())) {
                throw new CedulaDuplicadaException();
            }
            daoUsuario.actualizarPerfil(usuario, editado);
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("El nombre de usuario o la cédula ya están en uso.", e);
            }
            throw new IllegalStateException("No se pudieron guardar los cambios del perfil en MySQL.", e);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("No se pudieron guardar los cambios del perfil en MySQL.", e);
        }

        usuario.setNombreCompleto(editado.getNombreCompleto());
        usuario.setFechaNacimiento(editado.getFechaNacimiento());
        usuario.setNacionalidad(editado.getNacionalidad());
        usuario.setCedula(editado.getCedula());
        usuario.setAvatar(editado.getAvatar());
        usuario.setCorreoElectronico(editado.getCorreoElectronico());
        usuario.setNombreUsuario(editado.getNombreUsuario());
        usuario.setContrasenia(editado.getContrasenia());
    }
}
