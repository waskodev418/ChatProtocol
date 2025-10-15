package server;

import java.util.ArrayList;

import protocol.Packet;
import protocol.exception.ClientIDException;
import protocol.exception.DestinationNotFoundException;

public class ConnectionTable {

    private final ArrayList<Router> Router;
    private final ArrayList<String> CLIENT_ID;

    public ConnectionTable(){
        Router = new ArrayList<Router>();
        CLIENT_ID = new ArrayList<String>();
    }
    
    /**
     * Funzione per aggiungere un record ad una tabella
     * @param router su cui è connesso il client
     * @param clientID del client
     * @throws ClientIDException se l'ID del client non è univoco
     */
    public void addRecord(Router router, String clientID) throws ClientIDException {
    	synchronized (CLIENT_ID) {
    		//se il l'ID del client non è presente nella tabella allora

            try{
                findClientID(clientID);
            }catch (DestinationNotFoundException e){
    			synchronized (Router) {
    				//aggiungi ID e service
    				CLIENT_ID.add(clientID);
    				Router.add(router);
    			}
                return;
    		}
            throw new ClientIDException();
		}
    }
    
    /**
     * Funzione per rimuovere un record dalla tabella.
     * Utile quando un servizio chiude il socket.
     * 
     * @param router che vogliamo eliminare dalla tabella. La funzione rimuove anche il corrispettivo client
     */
    public void removeRecord(Router router) {
    	synchronized (CLIENT_ID) {
			synchronized (Router) {
				int index = findService(router);
				CLIENT_ID.remove(index);
				Router.remove(index);
			}
		}
    }
    
    /**
     * Funzione per trovare la posizione di un servizio nella tabella
     * @param router da trovare
     * @return indice della posizione del servizio (-1 se non è stato trovato)
     */
    public int findService(Router router) {
    	synchronized (Router) {
			return Router.indexOf(router);
		}
    }
    
    /**
     * Funzione per trovare la posizione dell'ID del client nella tabella
     * @param source ID del client da ricercare
     * @return posizione dell'ID
     * @throws DestinationNotFoundException se l'ID non è stato trovato
     */
    public int findClientID(String source) throws DestinationNotFoundException {
        synchronized (CLIENT_ID){
            int index = CLIENT_ID.indexOf(source);
            if(index == -1) {
            	throw new DestinationNotFoundException();
            }
            return index;
        }
    }
    
    /**
     * Funzione per accodare un messaggio per un client specifico
     * 
     * @param packet il pacchetto da accodare
     * @throws DestinationNotFoundException se la destinazione (ID del client) non è stato trovato
     */
    public void addMessage(Packet packet) throws DestinationNotFoundException{
        int index = findClientID(packet.getDestination());

        synchronized (Router){
            Router.get(index).queue(packet);
        }
    }
}
