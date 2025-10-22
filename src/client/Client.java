package client;

import protocol.Packet;
import protocol.PacketManager;
import protocol.ProtocolConstants;

import java.io.IOException;
import java.net.Socket;

public class Client {

    private final ClientCommunication MEDIUM;
    private final Socket SOCKET;
    private final String USER_ID;

    public Client(String userID, String ip, int port) throws IOException {
        this.USER_ID = userID;
        this.SOCKET = new Socket(ip, port);
        this.MEDIUM = new ClientCommunication(this.SOCKET, this.USER_ID);
        //stabilisce la connessione con un Hello packet
        this.MEDIUM.start();
    }

    public String getUserID(){
        return USER_ID;
    }

    /**
     * Funzione utile per inviare un messaggio
     *
     * @param destination ID dell'utente di destinazione
     * @param payload corpo del messaggio da inviare
     */
    public void write(String destination, String payload){
        write(new Packet(0, destination, USER_ID, payload));
    }

    /**
     * Funzione utile per inviare un pacchetto generico
     */
    public void write(Packet packet){
        this.MEDIUM.write(packet);
    }

    /**
     * Disconnessione controllata.
     *
     * Invia un pacchetto di disconnessione al server e chiude questo socket associato
     */
    public synchronized void disconnect(){
        write(PacketManager.getDisconnectionPacket((String)ProtocolConstants.serverID.getValore(), USER_ID));
        try {
            this.SOCKET.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Controlla se il socket è chiuso
     * @return il socket è chiuso?
     */
    public synchronized boolean isDisconnected(){
        return this.SOCKET.isClosed();
    }

    /**
     * Legge i messaggi in pendenza nel buffer reader del client.
     *
     * @return il pacchetto contenente il messaggio
     */
    public Packet read(){
        return this.MEDIUM.read();
    }
}
