package protocol.exception;

public class ProtocolException extends RuntimeException{

    public ProtocolException() {
        // TODO Auto-generated constructor stub
        super("Pacchetto non valido");
    }

    public ProtocolException(String message) {
        super(message);
        // TODO Auto-generated constructor stub
    }
}
