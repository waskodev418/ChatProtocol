package Server;

import CommunicationChannel.IOCommunication;
import Protocol.Packet;

import java.net.Socket;
import java.util.ArrayList;

public class Service extends IOCommunication<Packet> {

    private final ConnectionTable TABLE;
    public Service(Socket socket, ConnectionTable table){
        super(socket);
        TABLE = table;
    }

    public void run(){

    }
}
