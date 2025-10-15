package server;

import protocol.Forwarder;

import java.io.IOException;
import java.net.Socket;

public abstract class Router extends Forwarder {

    protected final ConnectionTable TABLE;
    
    public Router(Socket socket, ConnectionTable table) throws IOException{
        super(socket);
        TABLE = table;
    }
    
    /**
     * Funzione per terminare in maniera sicura la connessione
     */
    public void disconnect() {
    	//rimuove l'ID del client e se stesso dalla tabella delle connessioni
    	TABLE.removeRecord(this);
    	//chiude il socket
    	closeSocket();
    }

    public abstract void run();
}
