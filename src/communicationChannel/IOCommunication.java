package communicationChannel;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;

public abstract class IOCommunication<Type> extends Communication{

    // memoria buffer tramite la quale il thread può comunicare con gli altri thread
    private final Buffer<Type> BUFFER;

    public IOCommunication(Socket socket) {
        super(socket);
        BUFFER = new Buffer();
    }
    public IOCommunication(Socket socket, Buffer<Type> buffer) {
        super(socket);
        BUFFER = buffer;
    }

    /**
     * Estrae il primo elemento della coda.
     * Questo metodo è bloccante.
     *
     * @return primo elemento della coda
     */
    public Type dequeue(){
       return BUFFER.dequeue();
    }

    /**
     * Cerca di estrarre il primo elemento della coda.
     * Questo metodo non è bloccante e non assicura l'estrazione di un elemento.
     *
     * @return primo elemento della coda oppure null se la coda è vuota
     */
    public Type tryDequeue(){
        return BUFFER.tryDequeue();
    }

    /**
     * Accoda l'elemento.
     *
     * @param element è l'elemento da accodare
     */
    public void enqueue(Type element){
        if(element == null){
            return;
        }
        BUFFER.enqueue(element);
    }
}
