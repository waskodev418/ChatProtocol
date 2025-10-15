package communicationChannel;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;

public abstract class Communication extends Thread{

    protected final Socket SOCKET;

    /**
     * Costruttore della comunicazione per server.
     *
     * @param socket su cui è connessa la comunicazione
     */
    public Communication(Socket socket){
        this.SOCKET = socket;
    }

    /**
     * Costruttore della comunicazione per client.
     *
     * @param ip stringa contenente l'indirizzo IP
     * @param port numero che indica la porta logica
     * @throws IOException se non è possibile creare il socket
     */
    public Communication(String ip, int port) throws IOException {
        this.SOCKET = new Socket(ip, port);
    }

    public void closeSocket() {
        try {
            SOCKET.close();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            throw new RuntimeException("Impossibile chiudere il socket");
        }
    }

    public abstract void run();
}
