package main;

import client.Client;
import protocol.Packet;

import java.io.IOException;

public interface MainClient {

    /**
     * DISCLAIMER: Il client è solo un'implementazione di prova per testare il server
     */
    public static void client(){
        String userName = Tastiera.leggiStringa("Username utente: ");
        String ip = "127.0.0.1";
        int port = 8080;
        Client client = null;
        try {
            client = new Client(userName, ip, port);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        while(!client.isDisconnected()){

            client.ping(); //ping per mantenere attiva la connessione
            System.out.println("ricerca di nuovi messaggi ...\n");

            Packet packet = client.read();
            if(packet != null){
                display(packet);
            }

            String destinazione = Tastiera.leggiStringa("destinazione (invio per non scrivere): ");
            if(!destinazione.isBlank()){
                String payload = Tastiera.leggiStringa("messaggio: ");
                client.write(destinazione, payload);
            }
        }
    }

    public static void display(Packet packet){
        int flag = packet.getFlag();
        String destination = packet.getDestination();
        String source = packet.getSource();
        String payLoad = packet.getPayload();

        System.out.println("\n flag: " + flag +"\n destination: " +destination + "\n sorgente: "
                + source +"\n messaggio: " + payLoad + "\n---------------\n");
    }
}
