package modelo;

import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
public class ListaReproduccion {

    // Atributos
    private ArrayList<Cancion> canciones;
    private String fechaCreacion;
    private String nombre;
    private double calificacion;

    // Constructor
    public ListaReproduccion(ArrayList<Cancion> canciones, String fechaCreacion, String nombre, double calificacion) {
        setFechaCreacion(fechaCreacion);
        setNombre(nombre);
        setCalificacion(calificacion);
        setCanciones(canciones);
    }

    // Getters
    public ArrayList<Cancion> getCanciones() {
        return canciones;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public String getNombre() {
        return nombre;
    }

    public double getCalificacion() {
        return calcularCalificacion();
    }

    // Setters
    public void setCanciones(ArrayList<Cancion> canciones) {
        if (canciones != null && canciones.contains(null)) {
            throw new IllegalArgumentException("La lista contiene una canción nula.");
        }
        this.canciones = canciones == null ? new ArrayList<>() : canciones;
        calcularCalificacion();
    }

    public void setFechaCreacion(String fechaCreacion) {
        if (fechaCreacion == null || fechaCreacion.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar la fecha de creación de la lista.");
        }
        try {
            this.fechaCreacion = LocalDate.parse(fechaCreacion.trim()).toString();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ingrese una fecha de creación válida (AAAA-MM-DD).", e);
        }
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar el nombre de la lista.");
        }
        this.nombre = nombre.trim();
    }

    public void setCalificacion(double calificacion) {
        if (!Double.isFinite(calificacion) || calificacion < 0 || calificacion > 5) {
            throw new IllegalArgumentException("La calificación debe estar entre 0.0 y 5.0.");
        }
        this.calificacion = calificacion;
    }

    // Metodos
    public double calcularCalificacion() {
        if (canciones == null || canciones.isEmpty()) {
            this.calificacion = 0;
            return this.calificacion;
        }

        double suma = 0;

        for (Cancion cancion : canciones) {
            suma += cancion.getCalificacion();
        }

        this.calificacion = suma / canciones.size();
        return this.calificacion;
    }

    // toString()
    @Override
    public String toString() {
        return "Lista de reproduccion: " + nombre +
                "\nCanciones: " + canciones +
                "\nFecha de creacion: " + fechaCreacion +
                "\nCalificacion: " + getCalificacion();
    }
}
