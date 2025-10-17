package main;

import server.Server;
import java.io.IOException;

public class MainServer {

    public static void main(String[] args){
        int port = 8080;

        Server server = null;
        try {
            server = new Server(port);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        server.startListen();
        System.out.println("Server in ascolto sulla porta: " + port);
        //wait(30000);
        //server.stopListening();
        //System.out.println("Server non e' piu' in ascolto sulla porta: " + port);
    }

    public static void wait(int ms){
        Object lock = new Object();

        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
