package modelo;

public abstract class UsuarioSistema {

    // Atributos
    private String nombreCompleto;
    private String correoElectronico;
    private String nombreUsuario;
    private String contrasenia;

    // Constructor
    public UsuarioSistema(String nombreCompleto, String correoElectronico, String nombreUsuario, String contrasenia) {
        setNombreCompleto(nombreCompleto);
        setCorreoElectronico(correoElectronico);
        setNombreUsuario(nombreUsuario);
        setContrasenia(contrasenia);
    }

    // Getters
    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    // Setters
    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar un nombre completo.");
        }

        this.nombreCompleto = nombreCompleto.trim();
    }

    public void setCorreoElectronico(String correoElectronico) {
        if (correoElectronico == null
                || !correoElectronico.trim().matches("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+")) {
            throw new IllegalArgumentException("Debe ingresar un correo electrónico válido.");
        }

        this.correoElectronico = correoElectronico.trim();
    }

    public void setNombreUsuario(String nombreUsuario) {
        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar un nombre de usuario.");
        }

        this.nombreUsuario = nombreUsuario;
    }

    public void setContrasenia(String contrasenia) {
        if (contrasenia == null || contrasenia.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar una contraseña.");
        }
        this.contrasenia = contrasenia;
    }

    // Metodos
    public boolean validarContrasenia() {
        return esContraseniaValida(contrasenia);
    }

    // Regla de contrasenia reutilizable (la GUI puede validar sin crear un objeto)
    public static boolean esContraseniaValida(String contrasenia) {
        if (contrasenia == null || contrasenia.length() < 8 || contrasenia.length() > 12) {
            return false;
        }

        boolean tieneMayuscula = false;
        boolean tieneMinuscula = false;
        boolean tieneNumero = false;
        boolean tieneEspecial = false;

        for (int i = 0; i < contrasenia.length(); i++) {
            char c = contrasenia.charAt(i);

            if (Character.isUpperCase(c)) {
                tieneMayuscula = true;
            }

            if (Character.isLowerCase(c)) {
                tieneMinuscula = true;
            }

            if (Character.isDigit(c)) {
                tieneNumero = true;
            }

            if (!Character.isLetterOrDigit(c) && !Character.isWhitespace(c)) {
                tieneEspecial = true;
            }
        }

        return tieneMayuscula && tieneMinuscula && tieneNumero && tieneEspecial;
    }

    @Override
    public String toString() {
        return "Usuario del sistema: " + nombreCompleto + " (" + nombreUsuario + ")";
    }
}
