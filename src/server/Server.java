package server;

import protocol.Packet;
import server.connectionTable.utils.AddToTable;
import server.connectionTable.ConnectionTable;
import server.connectionTable.utils.RemoveFromTable;
import server.utils.Service;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    private final ServerSocket SERVER_SOCKET;
    private final ConnectionTable TABLE;
    private Boolean isListening = false;

    public Server(int port) throws IOException {
        this.SERVER_SOCKET = new ServerSocket(port);
        this.TABLE = new ConnectionTable();
    }

    /**
     * Accetta una connessione
     * @throws IOException per problemi relativi al socket durante l'attesa di una connessione
     */
    public synchronized void listen() throws IOException {
        Socket socket = this.SERVER_SOCKET.accept();

        //carica le funzioni della classe table da referenziare nel costruttore della classe "Service"
        AddToTable addToTable = TABLE::addRecord;
        RemoveFromTable removeFromTable = TABLE::removeRecord;

        //crea un istanza della classe Service e mette in esecuzione il thread associato
        new Service(socket, TABLE, addToTable, removeFromTable).start();
    }

    /**
     * Controlla se il server è in ascolto
     * @return se il server accetta le connessioni
     */
    public synchronized boolean isListening(){
        return isListening;
    }

    /**
     * Inizia l'ascolto sulla porta indicata nel costruttore
     */
    public synchronized void startListen(){

        if(isListening){
            return;
        }

        isListening = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                while(Server.this.isListening()){
                    try {
                        Server.this.listen();
                    } catch (IOException e) {
                        break;
                    }
                }
            }
        }).start();
    }

    /**
     * Smette di ascoltare sulla porta indicata nel costruttore
     */
    public synchronized void stopListening(){
        isListening = false;
    }

    /**
     * Ferma il server e tutti i thread al suo servizio.
     * Questo metodo non è reversibile
     */
    public synchronized void turnOff(){
        startListen();
        TABLE.killAllRouters();
    }
}
