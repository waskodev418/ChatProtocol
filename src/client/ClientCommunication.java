package client;

import protocol.Packet;
import protocol.PacketManager;

import java.io.IOException;
import java.net.Socket;

public class ClientCommunication extends Forwarder {
    private final String USER_ID;
    public ClientCommunication(Socket socket, String userID) throws IOException {
        super(socket);
        this.USER_ID = userID;
    }

    public void ping(){
        write(PacketManager.getPingPacket("@SERVER", USER_ID));
    }
    @Override
    public void run() {
        //invia Hello packet al server per iniziare la comunicazione
        Packet helloPacket = PacketManager.getHelloRequestPacket(USER_ID);
        write(helloPacket);

        //effettua un ping in maniera periodica
        while(!SOCKET.isClosed()){
            try {
                sleep(50000);
            } catch (InterruptedException e) {
                throw new RuntimeException("Errore generico");
            }
            ping();
        }
    }
}
