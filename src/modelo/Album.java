package modelo;

import java.util.ArrayList;
public class Album {

    // Atributos
    private String nombre;
    private String caratula;
    private ArrayList<Cancion> canciones;

    // Constructor
    public Album(String nombre, String caratula) {
        setNombre(nombre);
        setCaratula(caratula);
        this.canciones = new ArrayList<>();
    }

    // Getters
    public String getNombre() {
        return nombre;
    }

    public String getCaratula() {
        return caratula;
    }

    public ArrayList<Cancion> getCanciones() {
        return canciones;
    }

    // Setters
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar el nombre del álbum.");
        }
        this.nombre = nombre.trim();
    }

    public void setCaratula(String caratula) {
        this.caratula = caratula == null ? "" : caratula;
    }

    public void setCanciones(ArrayList<Cancion> canciones) {
        if (canciones != null && canciones.contains(null)) {
            throw new IllegalArgumentException("El álbum contiene una canción nula.");
        }
        this.canciones = canciones == null ? new ArrayList<>() : canciones;
    }

    // toString()
    @Override
    public String toString() {
        return "Album: " + nombre +
                "\nCaratula: " + caratula +
                "\nCanciones: " + canciones;
    }
}
