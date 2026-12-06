package excepciones;

public class CalificacionInvalidaException extends IllegalArgumentException {
    public CalificacionInvalidaException() {
        super("La calificación debe estar entre 0.0 y 5.0 y tener como máximo un decimal.");
    }
}
