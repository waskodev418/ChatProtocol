package server.connectionTable;

import java.util.HashMap;
import java.util.LinkedList;

import communicationChannel.Buffer;
import protocol.Packet;
import protocol.ProtocolConstants;
import protocol.exception.ClientIDException;
import protocol.exception.DestinationNotFoundException;
import server.ServerReader;

public class ConnectionTable extends Buffer<Packet> {

    private final HashMap<String, ServerReader> TABLE;
    private int threshold = 50;
    private final LinkedList<Router> ROUTER = new LinkedList<>();

    public ConnectionTable(){
        TABLE = new HashMap<>();
        spawnRouter();
    }

    /**
     * @return il numero di record della tabella
     */
    public int getSize(){
        synchronized (TABLE){
            return TABLE.size();
        }
    }

    /**
     * Controlla ed applica il modello slow start alla tabella
     */
    public synchronized void slowStartControl(){

        int size = getSize();
        int previousThreshold = threshold / 2;
        //margine per prevenire le fluttuazioni dei thread
        int margin = (int)(0.3 * threshold);

        //se il numero di record della tabella supera il limite + il margine allora
        if(size > threshold + margin){
            //raddoppia il limite
            threshold *= 2;
            //crea un nuovo router
            spawnRouter();

            //se il numero di record è inferiore al limite precedente (la metà di quello attuale) - il margine
            // e questo limite eguaglia o supera quello minimo assoluto allora
        } else if (size < previousThreshold - margin && previousThreshold >= 50){
            //dimezza il limite attuale
            threshold = previousThreshold;
            //elimina un router
            killRouter();
        }
    }

    /**
     * Elimina un thread di routing
     */
    private synchronized void killRouter(){
        ROUTER.remove().kill();
    }

    /**
     * Crea e lancia un thread di routing
     */
    private synchronized void spawnRouter(){
       Router nuovoRouter = new Router(this);
       nuovoRouter.start();
       ROUTER.add(nuovoRouter);
    }

    /**
     * Ricerca e posiziona il pacchetto nel buffer di uscita relativo alla sua destinazione
     * @param packet il messaggio da instradare
     * @throws DestinationNotFoundException quando la destinazione non è stata trovata
     */
    public void lookup(Packet packet) throws DestinationNotFoundException{

        synchronized (TABLE){
            try{
                TABLE.get(packet.getDestination()).write(packet);
            }catch (NullPointerException e){
                throw new DestinationNotFoundException();
            }
        }
    }

    /**
     * Aggiunge un record alla tabella
     * @param client l'oggetto associato alla connessione con il client
     * @throws ClientIDException quando il client da aggiungere ha un ID già presente nella tabella
     */
    public void addRecord(ServerReader client) throws ClientIDException{
        String key = client.getClientID();

        if(TABLE.containsKey(key)){
            throw new ClientIDException();
        }
        synchronized (TABLE){
            TABLE.put(key, client);
        }
    }

    /**
     * Rimuove un record dalla tabella
     * @param userID ID del client da rimouvere
     */
    public void removeRecord(String userID){
        synchronized (TABLE){
            TABLE.remove(userID);
        }
    }

    /**
     * Elimina tutti i router della tabella.
     * Utile per fermare il server associato in maniera completa
     */
    public synchronized void killAllRouters(){
        while(!ROUTER.isEmpty()){
            killRouter();
        }
    }
}
