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
        //wait(30000);
        //server.stopListening();
    }

    public static void wait(int ms){
        Object lock = new Object();

        synchronized (lock){
            try {
                lock.wait(ms);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
