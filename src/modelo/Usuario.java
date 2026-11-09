package modelo;

import java.time.LocalDate;
import java.time.Period;

public class Usuario extends UsuarioSistema {

    // Atributos
    private LocalDate fechaNacimiento;
    private String nacionalidad;
    private String cedula;
    private String avatar;

    // Constructor
    public Usuario(String nombreCompleto, LocalDate fechaNacimiento, String nacionalidad, String cedula, String avatar,
                   String correoElectronico, String nombreUsuario, String contrasenia) {
        super(nombreCompleto, correoElectronico, nombreUsuario, contrasenia);
        this.fechaNacimiento = fechaNacimiento;
        this.nacionalidad = nacionalidad;
        this.cedula = cedula;
        this.avatar = avatar;
    }

    // Getters
    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public String getCedula() {
        return cedula;
    }

    public String getAvatar() {
        return avatar;
    }

    // Setters
    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public void setNacionalidad(String nacionalidad) {
        this.nacionalidad = nacionalidad;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    // Metodos
    public boolean esMayorDeEdad() {
        int edad = Period.between(fechaNacimiento, LocalDate.now()).getYears();
        return edad >= 18;
    }

    // toString()
    public String toString() {
        return "Usuario: " + getNombreCompleto() + "\nFecha de nacimiento: " + fechaNacimiento +
                "\nNacionalidad: " + nacionalidad + "\nCedula: " + cedula +
                "\nAvatar: " + avatar + "\nCorreo electronico: " + getCorreoElectronico() +
                "\nNombre de usuario: " + getNombreUsuario();
    }
}
