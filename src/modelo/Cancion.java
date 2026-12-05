package modelo;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Cancion {
    // Atributos
    private String titulo;
    private String genero;
    private String artista;
    private String tipoArtista;
    private String compositor;
    private String fechaLanzamiento;
    private Album album;
    private double calificacion;
    private double precio;
    private int duracionSegundos; // e.g. 182 -> 3:02
    private String rutaAudio;      // URL o archivo local si lo hay

    // Constructor principal
    public Cancion(String titulo, String genero, String artista, String tipoArtista,
                   String compositor, String fechaLanzamiento, Album album,
                   double calificacion, double precio) {
        this(titulo, genero, artista, tipoArtista, compositor, fechaLanzamiento, album, calificacion, precio, 182, "");
    }

    public Cancion(String titulo, String genero, String artista, String tipoArtista,
                   String compositor, String fechaLanzamiento, Album album,
                   double calificacion, double precio, int duracionSegundos, String rutaAudio) {
        setTitulo(titulo);
        setGenero(genero);
        setArtista(artista);
        setTipoArtista(tipoArtista);
        setCompositor(compositor);
        setFechaLanzamiento(fechaLanzamiento);
        setAlbum(album);
        setCalificacion(calificacion);
        setPrecio(precio);
        setDuracionSegundos(duracionSegundos);
        setRutaAudio(rutaAudio);
    }

    // Getters
    public String getTitulo() { return titulo; }
    public String getGenero() { return genero; }
    public String getArtista() { return artista; }
    public String getTipoArtista() { return tipoArtista; }
    public String getCompositor() { return compositor; }
    public String getFechaLanzamiento() { return fechaLanzamiento; }
    public Album getAlbum() { return album; }
    public double getCalificacion() { return calificacion; }
    public double getPrecio() { return precio; }
    public int getDuracionSegundos() { return duracionSegundos; }
    public String getRutaAudio() { return rutaAudio; }

    // Setters
    public void setTitulo(String titulo) {
        this.titulo = validarTexto(titulo, "Debe ingresar el título de la canción.");
    }

    public void setGenero(String genero) {
        this.genero = validarTexto(genero, "Debe ingresar el género de la canción.");
    }

    public void setArtista(String artista) {
        this.artista = validarTexto(artista, "Debe ingresar el artista de la canción.");
    }

    public void setTipoArtista(String tipoArtista) {
        this.tipoArtista = validarTexto(tipoArtista, "Debe ingresar el tipo de artista.");
    }

    public void setCompositor(String compositor) {
        this.compositor = validarTexto(compositor, "Debe ingresar el compositor de la canción.");
    }

    public void setFechaLanzamiento(String fechaLanzamiento) {
        String fecha = validarTexto(fechaLanzamiento, "Debe ingresar la fecha de lanzamiento.");
        try {
            this.fechaLanzamiento = LocalDate.parse(fecha).toString();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ingrese una fecha de lanzamiento válida (AAAA-MM-DD).", e);
        }
    }

    public void setAlbum(Album album) { this.album = album; }

    public void setCalificacion(double calificacion) {
        if (!Double.isFinite(calificacion) || calificacion < 0 || calificacion > 5) {
            throw new IllegalArgumentException("La calificación debe estar entre 0.0 y 5.0.");
        }
        this.calificacion = calificacion;
    }

    public void setPrecio(double precio) {
        if (!Double.isFinite(precio) || precio < 0) {
            throw new IllegalArgumentException("El precio debe ser un número mayor o igual que cero.");
        }
        this.precio = precio;
    }

    public void setDuracionSegundos(int duracionSegundos) {
        if (duracionSegundos < 0) {
            throw new IllegalArgumentException("La duración no puede ser negativa.");
        }
        this.duracionSegundos = duracionSegundos;
    }

    public void setRutaAudio(String rutaAudio) {
        this.rutaAudio = rutaAudio == null ? "" : rutaAudio;
    }

    private String validarTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
        return valor.trim();
    }

    public String getDuracionFormateada() {
        int min = duracionSegundos / 60;
        int sec = duracionSegundos % 60;
        return String.format("%d:%02d", min, sec);
    }

    // toString()
    @Override
    public String toString() {
        return titulo + " - " + artista + " [" + getDuracionFormateada() + "]";
    }
}
