package server;

import communicationChannel.Buffer;
import communicationChannel.Reader;
import communicationChannel.Writer;
import protocol.Packet;
import protocol.ProtocolConstants;

import java.io.IOException;
import java.net.Socket;

public abstract class ServerReader extends Reader {

    private final Writer WRITER;
    protected String clientID;

    public ServerReader(Socket socket, Buffer<Packet> buffer) throws IOException {
        super(socket, buffer);
        //imposta il timeout del socket nel tempo stabilito dal protocollo
        socket.setSoTimeout((int)ProtocolConstants.packetLeasingTime.getValore());
        WRITER = new Writer(socket);
        WRITER.start();
    }

    public String getClientID(){
        return clientID;
    }

    /**
     * Inserisce il pacchetto nella coda di scrittura relativa allo stesso socket
     * referenziato da questo oggetto
     *
     * @param packet
     */
    public void write(Packet packet) {
        WRITER.enqueue(packet.toString());
    }

    /**
     * Chiude la connessione in maniera sicura e coerente con il protocollo
     */
    protected abstract void disconnect();
}
