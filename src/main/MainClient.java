package main;

import client.Client;
import protocol.Packet;

import java.io.IOException;

public interface MainClient {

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

            System.out.println("ricerca di nuovi messaggi ...\n");

            Packet packet = client.read();
            if(packet != null){
                display(packet);
            }


            String payload = Tastiera.leggiStringa("messaggio: ");
            String destinazione = Tastiera.leggiStringa("destinazione: ");
            client.write(destinazione, payload);
        }
    }

    public static void display(Packet packet){
        int flag = packet.getFlag();
        String destination = packet.getDestination();
        String source = packet.getSource();
        String payLoad = packet.getPayload();

        System.out.println("\nflag: " + flag +"\n destination: " +destination + "\n sorgente: "
                + source +"\n messaggio: " + payLoad + "\n ---fine messaggio--- \n");
    }
}
