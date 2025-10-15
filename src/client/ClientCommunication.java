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

        Packet helloPacket = PacketManager.getHelloPacket(USER_ID);
        write(helloPacket);

        while(!this.SOCKET.isClosed()){
            //scrive
            Packet packet = tryDequeue();
            if(packet != null){
                if(isDisconnectionPacket(packet)){
                    disconnect();
                    break;
                }
                write(packet);
            }

            //legge
            packet = read();
            if(packet != null){
                if(isDisconnectionPacket(packet)){
                    disconnect();
                    break;
                }
                queue(packet);
            }
        }
    }
}
