package protocol;

import communicationChannel.Communication;
import communicationChannel.IOCommunication;
import communicationChannel.Reader;
import communicationChannel.Writer;
import protocol.Packet;
import protocol.ProtocolController;
import protocol.ServerPacketManager;

import java.io.IOException;
import java.net.Socket;

public abstract class Forwarder extends Communication implements ServerPacketManager, ProtocolController {

    protected final Reader READER;
    protected final Writer WRITER;

    public Forwarder(Socket socket) throws IOException {
        super(socket);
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
     * Funzione per leggere i messaggi in arrivo.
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
     * Funzione per leggere i messaggi in arrivo.
     * È un metodo bloccante.
     *
     * @return il pacchetto inviato dal client
     */
    public Packet safeRead() {
        //utilizza tryDequeue() che non è bloccante
        String packet = READER.dequeue();
        return new Packet(packet);
    }

}
