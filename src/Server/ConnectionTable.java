package server;

import java.util.ArrayList;

import protocol.Packet;
import protocol.exception.ClientIDException;
import protocol.exception.DestinationNotFoundException;

public class ConnectionTable {

    private final ArrayList<Service> SERVICE;
    private final ArrayList<String> CLIENT_ID;

    public ConnectionTable(){
        SERVICE = new ArrayList<Service>();
        CLIENT_ID = new ArrayList<String>();
    }
    
    /**
     * Funzione per aggiungere un record ad una tabella
     * @param service su cui è connesso il client
     * @param clientID del client
     * @throws ClientIDException se l'ID del client non è univoco
     */
    public void addRecord(Service service, String clientID) throws ClientIDException {
    	synchronized (CLIENT_ID) {
    		//se il l'ID del client non è presente nella tabella allora
    		if(findClientID(clientID) == -1) {
    			synchronized (SERVICE) {
    				//aggiungi ID e service
    				CLIENT_ID.add(clientID);
    				SERVICE.add(service);
    			}
    		} else { //altrimenti
    			//lancia eccezione "ID client non è univoco"
    			throw new ClientIDException();
    		}
		}
    }
    
    /**
     * Funzione per rimuovere un record dalla tabella.
     * Utile quando un servizio chiude il socket.
     * 
     * @param service che vogliamo eliminare dalla tabella. La funzione rimuove anche il corrispettivo client
     */
    public void removeRecord(Service service) {
    	synchronized (CLIENT_ID) {
			synchronized (SERVICE) {
				int index = findService(service);
				CLIENT_ID.remove(index);
				SERVICE.remove(index);
			}
		}
    }
    
    /**
     * Funzione per trovare la posizione di un servizio nella tabella
     * @param service da trovare
     * @return indice della posizione del servizio (-1 se non è stato trovato)
     */
    public int findService(Service service) {
    	synchronized (SERVICE) {
			return SERVICE.indexOf(service);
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

        synchronized (SERVICE){
            SERVICE.get(index).queue(packet);
        }

    }
}
