package protocol.exception;

public class NotPacketException extends RuntimeException {

	public NotPacketException() {
		// TODO Auto-generated constructor stub
		super("String is not a packet");
	}

	public NotPacketException(String message) {
		super(message);
		// TODO Auto-generated constructor stub
	}

}
