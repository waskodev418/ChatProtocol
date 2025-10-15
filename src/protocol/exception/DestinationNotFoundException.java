package protocol.exception;

public class DestinationNotFoundException extends ClientIDException {

	public DestinationNotFoundException() {
		// TODO Auto-generated constructor 
		super("Destinazione non trovata");
	}

	public DestinationNotFoundException(String message) {
		super(message);
		// TODO Auto-generated constructor stub
	}

}
