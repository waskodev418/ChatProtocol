package server;

import protocol.Packet;
import protocol.ProtocolConstants;
import protocol.ProtocolController;
import protocol.exception.ClientIDException;
import protocol.exception.DestinationNotFoundException;

import java.io.IOException;
import java.net.Socket;

public class Service extends Router{

	private final String SERVER_ID = (String)ProtocolConstants.serverID.getValore();

    public Service(Socket socket, ConnectionTable table) throws IOException {
        super(socket, table);
    }

    /**
     * Funzione per instradare i pacchetti ricevuti dal client
     * 
     * @param packet ricevuto dal client
     */
    private void routing(Packet packet) {
    	try {
			TABLE.addMessage(packet);
		} catch (DestinationNotFoundException e) {
			// TODO Auto-generated catch block
			write(getSystemPacket(packet.getSource(), e.getMessage()));
		}
    }
    
    /**
     * Funzione per ottenere l'ID del client.
     * 
     * @return il server ha acquisito l'ID dell'host?
     */
    private boolean helloPacketsExchange() {
    	// legge il pacchetto
    	Packet helloRequest = read();
    	
    	//se il pacchetto non esiste oppure non è una hello request allora
    	if(helloRequest == null || !this.isHelloRequest(helloRequest)) {
    		return false;
    	}
    	
    	try {
    		//prende il clientID e ne controlla la regolartà
    		String clientID = helloRequest.getSource();
    		if(!ProtocolController.isIDValid(clientID)) {
    			//se l'ID non è regolare allora lancia un'eccezione
    			throw new ClientIDException();
    		}
    		//aggiunge il record alla tabella delle connessioni
			TABLE.addRecord(this, clientID);
		} catch (ClientIDException e) {
			// se l'ID del client non è univoco allora
			// invia un rude greeting packet
			write(this.getRudeGreetingPacket(helloRequest.getSource()));
			return false;
		}
    	
    	// se tutto è stato eseguito correttamente allora ritorna VERO
    	return true;
    }
    
    /**
     * Funzione che si occupa della lettura e dell'instradamento dei messaggi del client.
     * Questa funzione ha solo lo scopo di organizzare meglio il codice.
     */
    private void readFromClient() {
    	//legge il pacchetto
    	Packet packet = read();
    	if(packet == null) { // se non c'è alcun pacchetto allora
    		//la funzione termina
    		return;
    	}
    	
    	//Alla ricerca del tipo di messaggio
    	
    	if(isChatPacket(packet)) {//Se è un messaggio di chat allora
    		
    		//lo instrada verso il client corretto
			routing(packet); 
			
		} else if(isPingPacket(packet)) {
			//se è un ping
			if(isPacketForMe(packet, SERVER_ID)) { // se è per il server allora
				//risponde con un altro ping
				write(getPingPacket(packet.getSource())); 
			} else { // se non è per il server allora
				//instrada il pacchetto
				routing(packet); 
			}
		} else if(isDisconnectionPacket(packet)) { // se è un pacchetto di disconnessione allora
			// invia un pacchetto di disconnession a sua volta
			write(getDisconnectionPacket(packet.getSource())); 
			//si disconnette
			disconnect();
			
		} else {// se la flag non rientra nelle categorie precedenti allora
			//invia un messaggio di sistema al client
			write(getSystemPacket(packet.getSource(), "flag non valida"));
		}
    }

	private void writeToClient(){
		Packet packet = tryDequeue();
		if(packet == null){
			return;
		}

		write(packet);
	}
    
    public void run(){

		int count = 1;
    	//Inizia la connessione aspettandosi un hello packet
    	while(!helloPacketsExchange()) { // se hello packet non arriva allora
    		//termina la connessione
			try {
				synchronized (this){
					wait(500 * count);
				}
			}catch (InterruptedException e){
				disconnect();
				return;
			}

    		if(++count == 5){
				disconnect();
				return;
			}
    	}
    	
    	//ripete il ciclo all'infinito finché il socket è aperto
    	while(!SOCKET.isClosed()) {
    		
    		//legge un eventuale messaggio inviato dal client
    		readFromClient();
    		
    		//scrive un messaggio al client
			writeToClient();
    	}
    	disconnect();
    }
}
