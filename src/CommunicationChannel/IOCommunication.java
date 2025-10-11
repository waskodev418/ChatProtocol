package communicationChannel;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;

public abstract class IOCommunication<Type> extends Thread{

    protected final Socket SOCKET;
    
    // memoria buffer tramite la quale il thread può comunicare con gli altri thread
    protected final ArrayList<Type> BUFFER = new ArrayList<Type>();
    
    /**
     * Costruttore della comunicazione per server.
     * 
     * @param socket su cui è connessa la comunicazione
     */
    public IOCommunication(Socket socket){
        this.SOCKET = socket;
    }
    
    /**
     * Costruttore della comunicazione per client.
     * 
     * @param ip stringa contenente l'indirizzo IP
     * @param port numero che indica la porta logica
     * @throws IOException se non è possibile creare il socket
     */
    public IOCommunication(String ip, int port) throws IOException {
        this.SOCKET = new Socket(ip, port);
    }
    
    /**
     * Estrae il primo elemento della coda.
     * Questo metodo è bloccante.
     * 
     * @return primo elemento della coda
     */
    public Type dequeue(){
        try {
            synchronized (BUFFER) {
                while (BUFFER.isEmpty()) {
                	//blocca il thread. Accodare un elemento lo risveglia
                    BUFFER.wait(); 
                }

                Type msg = BUFFER.get(0);
                BUFFER.remove(0);
                return msg;
            }
            
        }catch (IllegalMonitorStateException | InterruptedException e){
        	//Errore con i monitor: probabile attesa infinita
            throw new RuntimeException("Monitor error");
        }
    }
    
    /**
     * Cerca di estrarre il primo elemento della coda.
     * Questo metodo non è bloccante e non assicura l'estrazione di un elemento. 
     * 
     * @return primo elemento della coda oppure null se la coda è vuota
     */
    public Type tryDequeue(){
        synchronized (BUFFER) {
            if(BUFFER.isEmpty()) {
            	return null; //coda vuota
            }

            Type msg = BUFFER.get(0);
            BUFFER.remove(0);
            return msg;
        }
    }

    /**
     * Accoda l'elemento.
     * 
     * @param element è l'elemento da accodare
     */
    public void queue(Type element){
        synchronized (BUFFER){
            BUFFER.add(element);
            
            //risveglia i thread in waiting su dequeue()
            BUFFER.notifyAll(); 
        }
    }
    
    public void closeSocket() {
    	try {
			SOCKET.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			throw new RuntimeException("Impossibile chiudere il socket");
		}
    }

    public abstract void run();
}
