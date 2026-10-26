import java.util.ArrayList;
public class ListaReproduccion {

    // Atributos
    private ArrayList<Cancion> canciones;
    private String fechaCreacion;
    private String nombre;
    private double calificacion;

    // Constructor
    public ListaReproduccion(ArrayList<Cancion> canciones, String fechaCreacion, String nombre, double calificacion) {
        this.canciones = canciones;
        this.fechaCreacion = fechaCreacion;
        this.nombre = nombre;
        this.calificacion = calificacion;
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
        this.canciones = canciones;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCalificacion(double calificacion) {
        this.calificacion = calificacion;
    }

    // Metodos
    public double calcularCalificacion() {
        if (canciones.isEmpty()) {
            return 0;
        }

        double suma = 0;

        for (Cancion cancion : canciones) {
            suma += cancion.getCalificacion();
        }

        return suma / canciones.size();
    }

    // toString()
    public String toString() {
        return "Lista de reproduccion: " + nombre +
                "\nCanciones: " + canciones +
                "\nFecha de creacion: " + fechaCreacion +
                "\nCalificacion: " + getCalificacion();
    }
}
