package server;

import communicationChannel.Buffer;
import communicationChannel.Reader;
import communicationChannel.Writer;
import protocol.Packet;
import protocol.PacketManager;
import protocol.ProtocolConstants;
import protocol.ProtocolController;

import java.io.IOException;
import java.net.Socket;

public class ServerReader extends Reader implements ProtocolController{

    private int maxPacket = (int)ProtocolConstants.packetLeasing.getValore();
    private final Writer WRITER;
    private final static String SERVER_ID = (String) ProtocolConstants.serverID.getValore();
    private String userID;


    public ServerReader(Socket socket, Buffer<Packet> buffer) throws IOException {
        super(socket, buffer);
        WRITER = new Writer(socket);
        WRITER.start();
    }

    public String getUserID(){
        return userID;
    }

    public void write(Packet packet){
        WRITER.enqueue(packet.toString());
    }

    @Override
    public void run() {

        while(!SOCKET.isClosed()){
            try {
                Packet packet = read();
                //Se il pacchetto è un ping per il server risponde subito
                if (this.isPingPacket(packet) && packet.getDestination().equals(SERVER_ID)) {
                    maxPacket = (int)ProtocolConstants.packetLeasing.getValore();
                    write(PacketManager.getPingPacket(packet.getSource(), SERVER_ID));
                } else {
                    maxPacket--;
                    enqueue(packet);
                }

                if(maxPacket == 0){
                    write(PacketManager.getDisconnectionPacket(packet.getSource()));
                    closeSocket();
                }
            } catch (IOException e) {
                // TODO Auto-generated catch block
                closeSocket();
                throw new RuntimeException("Errore di lettura, socket chiuso");
            }
        }
    }
}
