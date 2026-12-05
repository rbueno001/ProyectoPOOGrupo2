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
        setFechaNacimiento(fechaNacimiento);
        setNacionalidad(nacionalidad);
        setCedula(cedula);
        setAvatar(avatar);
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
        if (fechaNacimiento == null) {
            throw new IllegalArgumentException("Debe ingresar una fecha de nacimiento.");
        }

        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede estar en el futuro.");
        }

        this.fechaNacimiento = fechaNacimiento;
    }

    public void setNacionalidad(String nacionalidad) {
        if (nacionalidad == null || nacionalidad.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar la nacionalidad.");
        }

        this.nacionalidad = nacionalidad.trim();
    }

    public void setCedula(String cedula) {
        if (cedula == null || cedula.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar la cédula o el número de identificación.");
        }

        this.cedula = cedula.trim();
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar == null ? "" : avatar;
    }

    // Metodos
    public boolean esMayorDeEdad() {
        int edad = Period.between(fechaNacimiento, LocalDate.now()).getYears();
        return edad >= 18;
    }

    // toString()
    @Override
    public String toString() {
        return "Usuario: " + getNombreCompleto() + "\nFecha de nacimiento: " + fechaNacimiento +
                "\nNacionalidad: " + nacionalidad + "\nCedula: " + cedula +
                "\nAvatar: " + avatar + "\nCorreo electronico: " + getCorreoElectronico() +
                "\nNombre de usuario: " + getNombreUsuario();
    }
}
