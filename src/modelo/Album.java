package modelo;

import java.util.ArrayList;
public class Album {

    // Atributos
    private String nombre;
    private String caratula;
    private ArrayList<Cancion> canciones;

    // Constructor
    public Album(String nombre, String caratula) {
        this.nombre = nombre;
        this.caratula = caratula;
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
        this.nombre = nombre;
    }

    public void setCaratula(String caratula) {
        this.caratula = caratula;
    }

    public void setCanciones(ArrayList<Cancion> canciones) {
        this.canciones = canciones;
    }

    // toString()
    public String toString() {
        return "Album: " + nombre +
                "\nCaratula: " + caratula +
                "\nCanciones: " + canciones;
    }
}
