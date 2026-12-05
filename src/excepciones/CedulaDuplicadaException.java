package excepciones;

public class CedulaDuplicadaException extends IllegalArgumentException {

    public CedulaDuplicadaException() {
        super("Ya existe un usuario registrado con esa cédula.");
    }
}