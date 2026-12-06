package excepciones;

public class CompraDuplicadaException extends IllegalStateException {
    public CompraDuplicadaException() {
        super("Ya compró esta canción.");
    }
}
