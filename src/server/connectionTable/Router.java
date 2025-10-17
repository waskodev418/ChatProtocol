package server.connectionTable;

import protocol.Packet;
import protocol.PacketManager;
import protocol.exception.DestinationNotFoundException;

public class Router extends Thread {

    private final ConnectionTable TABLE;
    private boolean isRunning = true;

    public Router(ConnectionTable table){
        TABLE = table;
    }

    /**
     * @return se il router è ancora in vita
     */
    public synchronized boolean isRunning(){
        return isRunning;
    }

    /**
     * Elimina in maniera sicura questo thread
     */
    public synchronized void kill(){
        isRunning = false;
    }

    @Override
    public void run(){
        while(isRunning()){
            Packet packet = TABLE.dequeue();
            try{
                //instrada il pacchetto alla coda di scrittura del socket corretto
                TABLE.lookup(packet);
            } catch (DestinationNotFoundException e) { //destinazione non trovata
                try {
                    //invia il pacchetto di errore al client sorgente
                    TABLE.lookup(PacketManager.getSystemPacket(packet.getSource(), e.getMessage()));
                } catch (DestinationNotFoundException ex) { //se il client si è disconnesso
                    throw new RuntimeException("Client disconnesso");
                }
            }
            TABLE.slowStartControl();
        }
    }
}
