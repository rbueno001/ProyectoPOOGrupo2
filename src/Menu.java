import javax.swing.JOptionPane;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Menu {

    // Atributos
    private Administrador administrador;
    private ArrayList<Usuario> usuarios;

    // Constructor
    public Menu() {
        this.administrador = null;
        this.usuarios = new ArrayList<>();
    }

    // Metodos
    public void mostrarMenu() {
        while (true) {
            String seleccion = JOptionPane.showInputDialog(
                    "===== Menú =====\n" +
                            "1. Registrar usuario\n" +
                            "2. Iniciar sesion\n" +
                            "3. Registrar administrador\n" +
                            "4. Salir\n\n" +
                            "Seleccione una opción entre 1 y 4:");

            if (seleccion == null) {
                return;
            }

            int opcion;

            try {
                opcion = Integer.parseInt(seleccion);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Debe ingresar un número entre 1 y 4.");
                continue;
            }

            switch (opcion) {
                case 1:
                    if (administrador == null) {
                        JOptionPane.showMessageDialog(null, "Primero debe registrar un administrador.");
                        break;
                    }

                    String nombreCompleto;

                    do {
                        nombreCompleto = JOptionPane.showInputDialog("Ingrese el nombre completo del usuario:");

                        if (nombreCompleto == null) {
                            break;
                        }

                        if (nombreCompleto.trim().isEmpty()) {
                            JOptionPane.showMessageDialog(null, "Debe ingresar el nombre completo del usuario.");
                        }

                    } while (nombreCompleto != null && nombreCompleto.trim().isEmpty());

                    if (nombreCompleto == null) {
                        break;
                    }

                    LocalDate fechaNacimiento = null;

                    do {
                        String fecha = JOptionPane.showInputDialog(
                                "Ingrese la fecha de nacimiento (AAAA-MM-DD):");

                        if (fecha == null) {
                            break;
                        }

                        try {
                            fechaNacimiento = LocalDate.parse(fecha);
                        } catch (DateTimeParseException e) {
                            JOptionPane.showMessageDialog(null,
                                    "Fecha inválida. Utilice el formato AAAA-MM-DD.");
                        }

                    } while (fechaNacimiento == null);

                    if (fechaNacimiento == null) {
                        break;
                    }

                    if (fechaNacimiento.plusYears(18).isAfter(LocalDate.now())) {
                        JOptionPane.showMessageDialog(null,
                                "El usuario debe ser mayor de edad para registrarse.");
                        break;
                    }

                    String nacionalidad;

                    do {
                        nacionalidad = JOptionPane.showInputDialog("Ingrese la nacionalidad del usuario:");

                        if (nacionalidad == null) {
                            break;
                        }

                        if (nacionalidad.trim().isEmpty()) {
                            JOptionPane.showMessageDialog(null, "Debe ingresar la nacionalidad del usuario.");
                        }

                    } while (nacionalidad != null && nacionalidad.trim().isEmpty());

                    if (nacionalidad == null) {
                        break;
                    }

                    String cedula;

                    do {
                        cedula = JOptionPane.showInputDialog("Ingrese la cédula o el número de identificación del usuario:");

                        if (cedula == null) {
                            break;
                        }

                        if (cedula.trim().isEmpty()) {
                            JOptionPane.showMessageDialog(null, "Debe ingresar la cédula o el número de identificación del usuario.");
                        }

                    } while (cedula != null && cedula.trim().isEmpty());

                    if (cedula == null) {
                        break;
                    }

                    String avatar = JOptionPane.showInputDialog(
                            "Agregue un avatar para el usuario.\n\n" +
                                    "--------------------------------.\n" +
                                    "Este paso es opcional.\n" +
                                    "Si no desea agregar un avatar, presione OK para continuar:");

                    if (avatar == null) {
                        break;
                    }

                    String correoElectronico;

                    do {
                        correoElectronico = JOptionPane.showInputDialog("Ingrese el correo electrónico del usuario:");

                        if (correoElectronico == null) {
                            break;
                        }

                        if (correoElectronico.trim().isEmpty()) {
                            JOptionPane.showMessageDialog(null, "Debe ingresar el correo electrónico del usuario.");
                        }

                    } while (correoElectronico != null && correoElectronico.trim().isEmpty());

                    if (correoElectronico == null) {
                        break;
                    }

                    String nombreUsuario;

                    do {
                        nombreUsuario = JOptionPane.showInputDialog(
                                "Ingrese el nombre de usuario:");

                        if (nombreUsuario == null) {
                            break;
                        }

                        if (nombreUsuario.trim().isEmpty()) {
                            JOptionPane.showMessageDialog(null,
                                    "Debe ingresar el nombre de usuario.");
                        }

                    } while (nombreUsuario != null && nombreUsuario.trim().isEmpty());

                    if (nombreUsuario == null) {
                        break;
                    }

                    String contrasenia;
                    Usuario nuevoUsuario = null;

                    do {
                        contrasenia = JOptionPane.showInputDialog(
                                "Ingrese la contraseña del usuario:");

                        if (contrasenia == null) {
                            break;
                        }

                        nuevoUsuario = new Usuario(
                                nombreCompleto, fechaNacimiento, nacionalidad, cedula,
                                avatar, correoElectronico, nombreUsuario, contrasenia);

                        if (!nuevoUsuario.validarContrasenia()) {
                            JOptionPane.showMessageDialog(null,
                                    "La contraseña debe tener entre 8 y 12 caracteres, y al menos\n" +
                                            "una mayúscula, una minúscula, un número y un carácter especial.");
                        }

                    } while (contrasenia != null && !nuevoUsuario.validarContrasenia());

                    if (contrasenia == null) {
                        break;
                    }

                    String confirmarContrasenia;

                    do {
                        confirmarContrasenia = JOptionPane.showInputDialog(
                                "Confirme la contraseña del usuario:");

                        if (confirmarContrasenia == null) {
                            break;
                        }

                        if (!contrasenia.equals(confirmarContrasenia)) {
                            JOptionPane.showMessageDialog(null,
                                    "Las contraseñas no coinciden.\n" +
                                            "Inténtelo nuevamente.");
                        }

                    } while (confirmarContrasenia != null && !contrasenia.equals(confirmarContrasenia));

                    if (confirmarContrasenia == null) {
                        break;
                    }

                    usuarios.add(nuevoUsuario);

                    JOptionPane.showMessageDialog(null,
                            "Usuario registrado correctamente.");

                    break;

                case 2:
                    if (administrador == null) {
                        JOptionPane.showMessageDialog(null, "Primero debe registrar un administrador.");
                        break;
                    }

                    String usuarioLogin = JOptionPane.showInputDialog(
                            "Ingrese su nombre de usuario:");

                    if (usuarioLogin == null) {
                        break;
                    }

                    if (usuarioLogin.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(null,
                                "Debe ingresar su nombre de usuario.");
                        break;
                    }

                    String contraseniaLogin = JOptionPane.showInputDialog(
                            "Ingrese su contraseña:");

                    if (contraseniaLogin == null) {
                        break;
                    }

                    if (contraseniaLogin.isEmpty()) {
                        JOptionPane.showMessageDialog(null,
                                "Debe ingresar su contraseña.");
                        break;
                    }

                    if (administrador.getNombreUsuario().equals(usuarioLogin) &&
                            administrador.getContrasenia().equals(contraseniaLogin)) {

                        JOptionPane.showMessageDialog(null,
                                "Bienvenido(a), " + administrador.getNombreCompleto() + ".");

                        break;
                    }

                    boolean usuarioEncontrado = false;

                    for (Usuario usuario : usuarios) {
                        if (usuario.getNombreUsuario().equals(usuarioLogin) &&
                                usuario.getContrasenia().equals(contraseniaLogin)) {

                            JOptionPane.showMessageDialog(null,
                                    "Bienvenido(a), " + usuario.getNombreCompleto() + ".");

                            usuarioEncontrado = true;
                            break;
                        }
                    }

                    if (!usuarioEncontrado) {
                        JOptionPane.showMessageDialog(null,
                                "Nombre de usuario y/o contraseña incorrectos.");
                    }

                    break;

                case 3:
                    if (administrador != null) {
                        JOptionPane.showMessageDialog(null, "Ya existe un administrador registrado.");
                        break;
                    }

                    String nombreAdministrador;

                    do {
                        nombreAdministrador = JOptionPane.showInputDialog("Ingrese el nombre completo del administrador:");

                        if (nombreAdministrador == null) {
                            break;
                        }

                        if (nombreAdministrador.trim().isEmpty()) {
                            JOptionPane.showMessageDialog(null, "Debe ingresar el nombre completo del administrador.");
                        }

                    } while (nombreAdministrador != null && nombreAdministrador.trim().isEmpty());

                    if (nombreAdministrador == null) {
                        break;
                    }

                    String correoAdministrador;

                    do {
                        correoAdministrador = JOptionPane.showInputDialog("Ingrese el correo electrónico del administrador:");

                        if (correoAdministrador == null) {
                            break;
                        }

                        if (correoAdministrador.trim().isEmpty()) {
                            JOptionPane.showMessageDialog(null, "Debe ingresar el correo electrónico del administrador.");
                        }

                    } while (correoAdministrador != null && correoAdministrador.trim().isEmpty());

                    if (correoAdministrador == null) {
                        break;
                    }

                    String usuarioAdministrador;

                    do {
                        usuarioAdministrador = JOptionPane.showInputDialog("Ingrese el nombre de usuario del administrador:");

                        if (usuarioAdministrador == null) {
                            break;
                        }

                        if (usuarioAdministrador.trim().isEmpty()) {
                            JOptionPane.showMessageDialog(null, "Debe ingresar el nombre de usuario del administrador.");
                        }

                    } while (usuarioAdministrador != null && usuarioAdministrador.trim().isEmpty());

                    if (usuarioAdministrador == null) {
                        break;
                    }

                    String contraseniaAdministrador;
                    Administrador nuevoAdministrador = null;

                    do {
                        contraseniaAdministrador = JOptionPane.showInputDialog("Ingrese la contraseña del administrador:");

                        if (contraseniaAdministrador == null) {
                            break;
                        }

                        nuevoAdministrador = new Administrador(
                                nombreAdministrador, correoAdministrador, usuarioAdministrador, contraseniaAdministrador);

                        if (!nuevoAdministrador.validarContrasenia()) {
                            JOptionPane.showMessageDialog(null,
                                    "La contraseña debe tener entre 8 y 12 caracteres, y al menos " +
                                            "una mayúscula, una minúscula, un número y un carácter especial.");
                        }

                    } while (contraseniaAdministrador != null && !nuevoAdministrador.validarContrasenia());

                    if (contraseniaAdministrador == null) {
                        break;
                    }

                    String confirmarContraseniaAdministrador;

                    do {
                        confirmarContraseniaAdministrador = JOptionPane.showInputDialog(
                                "Confirme la contraseña del administrador:");

                        if (confirmarContraseniaAdministrador == null) {
                            break;
                        }

                        if (!contraseniaAdministrador.equals(confirmarContraseniaAdministrador)) {
                            JOptionPane.showMessageDialog(null,
                                    "Las contraseñas no coinciden.\n" +
                                            "Inténtelo nuevamente.");
                        }

                    } while (confirmarContraseniaAdministrador != null &&
                            !contraseniaAdministrador.equals(confirmarContraseniaAdministrador));

                    if (confirmarContraseniaAdministrador == null) {
                        break;
                    }

                    administrador = nuevoAdministrador;
                    JOptionPane.showMessageDialog(null, "Administrador registrado correctamente.");

                    break;

                case 4:
                    JOptionPane.showMessageDialog(null, "Ha salido del sistema.");
                    return;

                default:
                    JOptionPane.showMessageDialog(null, "Opción inválida");
            }
        }
    }
}
