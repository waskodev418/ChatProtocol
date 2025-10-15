package communicationChannel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class Reader extends IOCommunication<String> {

	private final BufferedReader READER;
	
	public Reader(Socket socket) throws IOException {
        super(socket);
        READER = new BufferedReader(new InputStreamReader(this.SOCKET.getInputStream()));
    }

    /**
     * Funzione per leggere sul canale di comunicazione.
     * È un metodo bloccante.
     * 
     * @return messaggio (String) ricevuto
     * @throws IOException
     */
    public String read() throws IOException {
        try {
            return READER.readLine();
        } catch (SocketTimeoutException e) {
            return null;
        }
    }

    @Override
    public void run() {
        while(!SOCKET.isClosed()){
            try {
				queue(read());
			} catch (IOException e) {
				// TODO Auto-generated catch block
                closeSocket();
				throw new RuntimeException("lettura fallita. Socket chiuso");
			}
        }
    }

}
