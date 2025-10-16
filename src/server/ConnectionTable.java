package server;

import java.util.ArrayList;

import communicationChannel.Buffer;
import communicationChannel.IOCommunication;
import protocol.Packet;
import protocol.exception.ClientIDException;
import protocol.exception.DestinationNotFoundException;

public class ConnectionTable extends Buffer<Packet> {

    private final ArrayList<ServerReader> TABLE;

    public ConnectionTable(){
        TABLE = new ArrayList<ServerReader>();
    }
    
    //da rifare
}
