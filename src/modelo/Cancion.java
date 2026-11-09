package modelo;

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
        this.titulo = titulo;
        this.genero = genero;
        this.artista = artista;
        this.tipoArtista = tipoArtista;
        this.compositor = compositor;
        this.fechaLanzamiento = fechaLanzamiento;
        this.album = album;
        this.calificacion = calificacion;
        this.precio = precio;
        this.duracionSegundos = duracionSegundos;
        this.rutaAudio = rutaAudio;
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
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setGenero(String genero) { this.genero = genero; }
    public void setArtista(String artista) { this.artista = artista; }
    public void setTipoArtista(String tipoArtista) { this.tipoArtista = tipoArtista; }
    public void setCompositor(String compositor) { this.compositor = compositor; }
    public void setFechaLanzamiento(String fechaLanzamiento) { this.fechaLanzamiento = fechaLanzamiento; }
    public void setAlbum(Album album) { this.album = album; }
    public void setCalificacion(double calificacion) { this.calificacion = calificacion; }
    public void setPrecio(double precio) { this.precio = precio; }
    public void setDuracionSegundos(int duracionSegundos) { this.duracionSegundos = duracionSegundos; }
    public void setRutaAudio(String rutaAudio) { this.rutaAudio = rutaAudio; }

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
