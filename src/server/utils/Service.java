package server.utils;

import communicationChannel.Buffer;
import protocol.Packet;
import protocol.PacketManager;
import protocol.ProtocolConstants;
import protocol.ProtocolController;
import protocol.exception.ClientIDException;
import server.ServerReader;
import server.connectionTable.utils.AddToTable;
import server.connectionTable.utils.RemoveFromTable;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class Service extends ServerReader {
    private final static String SERVER_ID = (String) ProtocolConstants.serverID.getValore();
    private final AddToTable ADD_RECORD;
    private final RemoveFromTable REMOVE_RECORD;


    public Service(Socket socket, Buffer<Packet> buffer, AddToTable addToTable, RemoveFromTable removeFromTable) throws IOException {
        super(socket, buffer);
        this.ADD_RECORD = addToTable;
        this.REMOVE_RECORD = removeFromTable;
    }

    /**
     * Funzione per ottenere l'ID del client.
     *
     * @return il server ha acquisito l'ID dell'host?
     */
    private boolean helloPacketReceive() throws Exception {
        // legge il pacchetto
        Packet helloRequest = read();

        //se il pacchetto non esiste oppure non è una hello request allora
        if(helloRequest == null || !ProtocolController.isHelloRequest(helloRequest)) {
            return false;
        }

        try {
            //prende il clientID e ne controlla la regolartà
            clientID = helloRequest.getSource();
            if(!ProtocolController.isIDValid(clientID)) {
                //se l'ID non è regolare allora lancia un'eccezione
                throw new ClientIDException();
            }
            //aggiunge il record alla tabella delle connessioni
            ADD_RECORD.exec(this);
        } catch (ClientIDException e) {
            // se l'ID del client non è univoco allora
            // invia un rude greeting packet
            write(PacketManager.getRudeGreetingPacket(helloRequest.getSource()));
            return false;
        }
        // se tutto è stato eseguito correttamente allora ritorna VERO
        return true;
    }

    private boolean helloPacketExchange() throws Exception {
        int count = 0;
        //Inizia la connessione aspettandosi un hello packet
        while(!helloPacketReceive()) { // se hello packet non arriva allora
            //aspetta un po' di tempo e poi riprova
            Thread.sleep(500L * ++count);

            if(count > 5){
                //termina la connessione
                return false;
            }
        }
        return true;
    }

    @Override
    protected void disconnect(){
        //invia un pacchetto di disconnessione al client e il writer chiuderà il socket associato
        write(PacketManager.getDisconnectionPacket(clientID, SERVER_ID));
        //rimuove il client dalla tabella
        REMOVE_RECORD.exec(clientID);
    }

    @Override
    public void run() {
        try {
            if(!helloPacketExchange()){
                return;
            }

            while(!SOCKET.isClosed()){
                Packet packet = read();

                if(!packet.getSource().equals(clientID)){
                    write(PacketManager.getSystemPacket(clientID, "Sorgente diversa dall'ID"));
                    continue;
                }

                //Se il pacchetto è un ping per il server risponde subito
                if (ProtocolController.isPingPacket(packet) && packet.getDestination().equals(SERVER_ID)) {
                    write(PacketManager.getPingPacket(packet.getSource(), SERVER_ID));
                } else {
                    //accoda il messaggio per essere instradato
                    enqueue(packet);
                }
            }
        } catch (SocketTimeoutException e) {
            throw new RuntimeException("Client IDLE");
        } catch (IOException e) {
            // TODO Auto-generated catch block
            throw new RuntimeException("Comunicazione terminata");
        } catch (Exception e) {
            throw new RuntimeException("Hello Packet Exchange fallita. Comunicazione terminata");
        }
        finally {
            disconnect();
        }
    }
}
