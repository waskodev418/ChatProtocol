package server.connectionTable;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.concurrent.locks.ReentrantReadWriteLock;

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
    private final ReentrantReadWriteLock LOCK = new ReentrantReadWriteLock();

    public ConnectionTable(){
        TABLE = new HashMap<>();
        spawnRouter();
    }

    /**
     * @return il numero di record della tabella
     */
    public int getSize(){
        try {
            LOCK.readLock().lock();
            return TABLE.size();
        }finally {
            LOCK.readLock().unlock();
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
        try{
            LOCK.readLock().lock();
            TABLE.get(packet.getDestination()).write(packet);
        }catch (NullPointerException e){
            throw new DestinationNotFoundException();
        } finally {
            LOCK.readLock().unlock();
        }
    }

    /**
     * Inoltra il pacchetto a tutti i client connessi
     * @param packet il messaggio da instradare
     */
    public void broadcast(Packet packet) throws DestinationNotFoundException{
        try{
            LOCK.readLock().lock();
            if (TABLE.size() == 1){
                throw new DestinationNotFoundException("Nessun'altro client connesso");
            }
            TABLE.forEach((String key, ServerReader record) ->{
                if(!packet.getSource().equals(key)){
                    record.write(packet);
                }
            });
        } finally {
            LOCK.readLock().unlock();
        }
    }

    /**
     * Aggiunge un record alla tabella
     * @param client l'oggetto associato alla connessione con il client
     * @throws ClientIDException quando il client da aggiungere ha un ID già presente nella tabella
     */
    public void addRecord(ServerReader client) throws ClientIDException{
        try{
            LOCK.writeLock().lock();
            String key = client.getClientID();

            if(TABLE.containsKey(key)){
                throw new ClientIDException();
            }
            TABLE.put(key, client);
        }finally {
            LOCK.writeLock().unlock();
        }

    }

    /**
     * Rimuove un record dalla tabella
     * @param userID ID del client da rimouvere
     */
    public void removeRecord(String userID){
        try{
            LOCK.writeLock().lock();
            TABLE.remove(userID);
        }finally {
            LOCK.writeLock().unlock();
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
