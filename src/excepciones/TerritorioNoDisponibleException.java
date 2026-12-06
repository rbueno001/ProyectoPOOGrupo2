package excepciones;

public class TerritorioNoDisponibleException extends IllegalArgumentException {
    public TerritorioNoDisponibleException(String territorio) {
        super("El servicio no está disponible en el territorio: " + territorio + ".");
    }
}
