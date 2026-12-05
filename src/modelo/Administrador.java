package modelo;


public class Administrador extends UsuarioSistema {

    // Constructor
    public Administrador(String nombreCompleto, String correoElectronico, String nombreUsuario, String contrasenia) {
        super(nombreCompleto, correoElectronico, nombreUsuario, contrasenia);
    }

    @Override
    public String toString() {
        return "Administrador: " + getNombreCompleto() + " (" + getNombreUsuario() + ")";
    }
}
