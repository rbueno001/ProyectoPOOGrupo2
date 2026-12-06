package excepciones;

public class SaldoInsuficienteException extends IllegalStateException {
    public SaldoInsuficienteException() {
        super("El saldo es insuficiente.");
    }
}
