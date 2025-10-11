package server;

import communicationChannel.IOCommunication;
import communicationChannel.Reader;
import communicationChannel.Writer;
import protocol.Packet;
import protocol.ProtocolController;
import protocol.ServerPacketManager;
import protocol.exception.ClientIDException;
import protocol.exception.DestinationNotFoundException;

import java.io.IOException;
import java.net.Socket;

public class Service extends IOCommunication<Packet> implements ServerPacketManager, ProtocolController {

    private final ConnectionTable TABLE;
    private final Reader READER;
    private final Writer WRITER;
    private final static String SERVER_ID = "@SERVER";
    
    public Service(Socket socket, ConnectionTable table) throws IOException{
        super(socket);
        TABLE = table;
        READER = new Reader(socket);
        WRITER = new Writer(socket);
        READER.start();
        WRITER.start();
    }
    
    /**
     * Funzione per scrivere al client
     * 
     * @param packet da inviare al client
     */
    public void write(Packet packet) {
    	//converte il pacchetto in una stringa
    	String msg = packet.toString();
    	WRITER.queue(msg);
    }
    
    /**
     * Funzione per leggere i messaggi in pendenza del client.
     * Non è un metodo bloccante.
     * 
     * @return il pacchetto inviato dal client oppure null
     */
    public Packet read() {
    	//utilizza tryDequeue() che non è bloccante
    	String packet = READER.tryDequeue();
    	
    	if(packet != null) {
    		return new Packet(packet);
    	}else {
    		return null;
    	}
    	
    }
    
    /**
     * Funzione per terminare in maniera sicura la connessione
     */
    public void disconnect() {
    	//rimuove l'ID del client e se stesso dalla tabella delle connessioni
    	TABLE.removeRecord(this);
    	//chiude il socket
    	closeSocket();
    }
    
//-----------------------------------------------------------------------------------------------------------   
//Da qui in poi ci sono solo funzioni procedurali strettamente connesse con il run() ------------------------
//-----------------------------------------------------------------------------------------------------------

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
    
    public void run(){
    	
    	//Inizia la connessione aspettandosi un hello packet
    	if(!helloPacketsExchange()) { // se hello packet non arriva allora
    		//termina la connessione
    		disconnect();
    		return;
    	}
    	
    	//ripete il ciclo all'infinito finché il socket è aperto
    	while(!SOCKET.isClosed()) {
    		
    		/*
    		 * Questo thread fa 2 cose
    		 * 	1 -> legge i messaggi del client e li posiziona nei buffer giusti (fatto)
    		 * 	2 -> scrive al client i messaggi 
    		 */
    		
    		//legge un eventuale messaggio inviato dal client
    		readFromClient();
    		
    		//scrive un messaggio al client
    	
    	}
    	
    }
}
