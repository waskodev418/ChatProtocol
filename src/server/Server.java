package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    private final ServerSocket SERVER_SOCKET;
    private final ConnectionTable TABLE;
    private Boolean isListening = false;

    public Server(int port) throws IOException {
        this.SERVER_SOCKET = new ServerSocket(port);
        this.TABLE = new ConnectionTable();
    }

    public synchronized void listening() throws IOException {
        Socket socket = this.SERVER_SOCKET.accept();
        new Service(socket, TABLE).start();
    }

    public boolean isListening(){
        synchronized (isListening){
            return (isListening);
        }
    }

    public synchronized void startListen(){

        if(isListening){
            return;
        }

        isListening = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                while(Server.this.isListening()){
                    try {
                        Server.this.listening();
                    } catch (IOException e) {
                        break;
                    }
                }
            }
        }).start();
    }

    public void stopListening(){
        synchronized (isListening){
            isListening = false;
        }
    }
}
