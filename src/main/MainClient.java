package main;

import client.Client;
import protocol.Packet;
import protocol.PacketManager;
import protocol.ProtocolConstants;
import protocol.ProtocolController;

import java.io.IOException;

public interface MainClient {

    /**
     * DISCLAIMER: Il client è solo un'implementazione di prova per testare il server
     */
    public static void client(){

        Client client = connection();

        try {
            while (!client.isDisconnected()) {

                System.out.println("ricerca di nuovi messaggi ...\n");

                Packet packet = client.read();
                do {

                    if (packet != null) {
                        display(packet, client);
                    }
                    packet = client.read();
                } while (packet != null);

                //parse dei messaggi
                String destinazione = Tastiera.leggiStringa("destinazione (invio per non scrivere): ");
                if (!destinazione.isBlank()) {
                    if(destinazione.equals(ProtocolConstants.broadcastID.getValore()) || destinazione.equalsIgnoreCase("broadcast")){
                        client.write(PacketManager.getHelloDiscoveryPacket(client.getUserID()));
                    } else {
                        String payload = Tastiera.leggiStringa("messaggio: ");
                        client.write(destinazione, payload);
                    }
                }
            }
        } finally {
            client.disconnect();
        }
    }
    public static Client connection(){
        String userName = Tastiera.leggiStringa("Username utente: ");
        String ip = "127.0.0.1";
        int port = 8080;
        Client client = null;
        try {
            client = new Client(userName, ip, port);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return client;
    }

    public static void display(Packet packet,Client client){
        int flag = packet.getFlag();
        String destination = packet.getDestination();
        String source = packet.getSource();
        String payLoad = packet.getPayload();

        System.out.println("\n flag: " + flag +"\n destination: " +destination + "\n sorgente: "
                + source +"\n messaggio: " + payLoad + "\n---------------\n");

        //gestione della discovery
        if(ProtocolController.isDiscoveryPacket(packet)){
            String risposta = null;
            do{
                risposta = Tastiera.leggiStringa("Rispondere al pacchetto discovery? (s/n)");
            }while(!(risposta.equalsIgnoreCase("s") || risposta.equalsIgnoreCase("n")));

            if(risposta.equalsIgnoreCase("s")){
                client.write(PacketManager.getHelloPacket(packet.getSource(), client.getUserID()));
                System.out.println("Rispota di discovery inviata!");
            } else {
                System.out.println("Discovery scartato");
            }
        }
    }
}
