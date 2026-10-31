public class UsuarioSistema {

    // Atributos
    private String nombreCompleto;
    private String correoElectronico;
    private String nombreUsuario;
    private String contrasenia;

    // Constructor
    public UsuarioSistema(String nombreCompleto, String correoElectronico, String nombreUsuario, String contrasenia) {
        this.nombreCompleto = nombreCompleto;
        this.correoElectronico = correoElectronico;
        this.nombreUsuario = nombreUsuario;
        this.contrasenia = contrasenia;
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
        this.nombreCompleto = nombreCompleto;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public void setContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
    }

    // Metodos
    public boolean validarContrasenia() {
        if (contrasenia == null || contrasenia.length() < 8 || contrasenia.length() > 12) {
            return false;
        }

        boolean tieneMayuscula = false;
        boolean tieneMinuscula = false;
        boolean tieneNumero = false;
        boolean tieneEspecial = false;

        for (int i = 0; i < contrasenia.length(); i++) {
            if (Character.isUpperCase(contrasenia.charAt(i))) {
                tieneMayuscula = true;
            }

            if (Character.isLowerCase(contrasenia.charAt(i))) {
                tieneMinuscula = true;
            }

            if (Character.isDigit(contrasenia.charAt(i))) {
                tieneNumero = true;
            }

            if (!Character.isLetterOrDigit(contrasenia.charAt(i)) &&
                    !Character.isWhitespace(contrasenia.charAt(i))) {
                tieneEspecial = true;
            }
        }

        if (!tieneMayuscula) return false;
        if (!tieneMinuscula) return false;
        if (!tieneNumero) return false;
        if (!tieneEspecial) return false;

        return true;
    }
}
