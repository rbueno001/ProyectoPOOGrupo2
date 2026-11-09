package servicio;

import modelo.Administrador;
import modelo.Album;
import modelo.Cancion;
import modelo.ListaReproduccion;
import modelo.Usuario;
import modelo.UsuarioSistema;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

    // Atributos
    private Administrador administrador;
    private final ArrayList<Usuario> usuarios;
    private final ArrayList<Album> albumes;
    private final ArrayList<Cancion> canciones;
    private final ArrayList<ListaReproduccion> listasReproduccion;

    // Constructor
    public SistemaMusical() {
        this.administrador = null;
        this.usuarios = new ArrayList<>();
        this.albumes = new ArrayList<>();
        this.canciones = new ArrayList<>();
        this.listasReproduccion = new ArrayList<>();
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

        administrador = new Administrador(nombreCompleto, correoElectronico, nombreUsuario, contrasenia);
        return administrador;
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
                && administrador.getContrasenia().equals(contrasenia)) {
            return administrador;
        }

        for (Usuario usuario : usuarios) {
            if (usuario.getNombreUsuario().equals(nombreUsuario)
                    && usuario.getContrasenia().equals(contrasenia)) {
                return usuario;
            }
        }

        throw new IllegalArgumentException("Nombre de usuario y/o contraseña incorrectos.");
    }

    // ---------------------------------------------------------------
    // Catalogo musical (todavia sin reglas de negocio propias; punto de partida)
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
}
