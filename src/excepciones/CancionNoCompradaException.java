package excepciones;

public class CancionNoCompradaException extends IllegalStateException {
    public CancionNoCompradaException() {
        super("Debe comprar la canción antes de calificarla.");
    }
}
