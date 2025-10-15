package client;

import protocol.Packet;
import protocol.PacketManager;

import java.io.IOException;
import java.net.Socket;

public class Client {

    private final ClientCommunication CLIENT;
    private final Socket SOCKET;

    private final String USER_ID;

    public Client(String userID, String ip, int port) throws IOException {
        this.USER_ID = userID;
        this.SOCKET = new Socket(ip, port);
        this.CLIENT = new ClientCommunication(this.SOCKET, this.USER_ID);
        this.CLIENT.start();
    }

    public void write(String destination, String payload){
        write(new Packet(0, destination, USER_ID, payload));
    }

    public void write(Packet packet){
        this.CLIENT.write(packet);
    }

    public synchronized void disconnect(){
        write(PacketManager.getDisconnectionPacket(USER_ID));
        try {
            this.SOCKET.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized boolean isDisconnected(){
        return this.SOCKET.isClosed();
    }

    public Packet read(){
        return this.CLIENT.tryDequeue();
    }
}
