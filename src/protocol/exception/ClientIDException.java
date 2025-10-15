package protocol.exception;

public class ClientIDException extends Exception {

	public ClientIDException() {
		// TODO Auto-generated constructor stub
		super("client ID non e' univoco");
	}

	public ClientIDException(String message) {
		super(message);
		// TODO Auto-generated constructor stub
	}


}
