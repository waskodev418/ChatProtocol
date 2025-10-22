package server.connectionTable;

import protocol.Packet;
import protocol.PacketManager;
import protocol.ProtocolConstants;
import protocol.ProtocolController;
import protocol.exception.DestinationNotFoundException;

import protocol.exception.ProtocolException;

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

    /**
     * Funzione per instradare il pacchetto nella tabella {@link server.connectionTable.ConnectionTable}
     *
     * @param packet il pacchetto da instradare
     * @throws DestinationNotFoundException se non viene trovato il client corrispondente nella tabella
     * @throws ProtocolException se le flag del pacchetto non sono accettate
     */
    public void lookup(Packet packet) throws DestinationNotFoundException, ProtocolException {
        if (ProtocolController.isDiscoveryPacket(packet)) {
            TABLE.broadcast(packet);
        } else if (ProtocolController.isChatPacket(packet)) {
            TABLE.lookup(packet);
        } else {
            throw new ProtocolException();
        }
    }

    @Override
    public void run(){
        while(isRunning()){
            Packet packet = TABLE.dequeue();
            try{
                //instrada il pacchetto alla coda di scrittura del socket corretto
                lookup(packet);
            } catch (DestinationNotFoundException | ProtocolException e) { //destinazione non trovata oppure errori con i flag
                try {
                    //invia il pacchetto di errore al client sorgente
                    TABLE.lookup(PacketManager.getSystemPacket(packet.getSource(), e.getMessage()));
                } catch (DestinationNotFoundException ex) { //se il client si è disconnesso
                    throw new RuntimeException("Client disconnesso");
                }
            }
            TABLE.slowStartControl(); //per eventualmente incrementare il numero di routers
        }
    }
}
