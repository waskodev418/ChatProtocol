package client;

import protocol.Forwarder;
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

    @Override
    public void run() {

        //invia Hello packet al server per iniziare la comunicazione
        Packet helloPacket = PacketManager.getHelloPacket(USER_ID);
        write(helloPacket);
    }
}
