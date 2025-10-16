package communicationChannel;

import java.util.ArrayList;
import java.util.LinkedList;

public class Buffer<Type> {
    // memoria buffer tramite la quale il thread può comunicare con gli altri thread
    private final LinkedList<Type> BUFFER = new LinkedList<>();

    public Buffer(){}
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

                return BUFFER.pop();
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

            return BUFFER.pop();
        }
    }

    /**
     * Accoda l'elemento.
     *
     * @param element è l'elemento da accodare
     */
    public void enqueue(Type element){
        synchronized (BUFFER){
            BUFFER.add(element);

            //risveglia i thread in waiting su dequeue()
            BUFFER.notifyAll();
        }
    }
}
