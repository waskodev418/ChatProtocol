package Server;

import Protocol.Packet;

import java.util.ArrayList;

public class ConnectionTable {

    private final ArrayList<Service> SERVICE;
    private final ArrayList<String> CLIENT_ID;

    public ConnectionTable(){
        SERVICE = new ArrayList<Service>();
        CLIENT_ID = new ArrayList<String>();
    }

    public int findClientID(String source){
        synchronized (CLIENT_ID){
            return CLIENT_ID.indexOf(source);
        }
    }

    public void addMessage(Packet packet){
        int index = findClientID(packet.getDestination());

        synchronized (SERVICE){
            SERVICE.get(index).queue(packet);
        }

    }
}
