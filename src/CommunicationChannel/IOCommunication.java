package CommunicationChannel;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;

public abstract class IOCommunication<Type> extends Thread{

    protected final Socket SOCKET;
    private final ArrayList<Type> BUFFER = new ArrayList<Type>();
    public IOCommunication(Socket socket){
        this.SOCKET = socket;
    }

    public IOCommunication(String ip, int port) throws IOException {
        this.SOCKET = new Socket(ip, port);
    }

    public Type dequeue(){
        try {
            synchronized (BUFFER) {
                while (BUFFER.isEmpty()) {
                    BUFFER.wait();
                }

                Type msg = BUFFER.get(0);
                BUFFER.remove(0);
                return msg;
            }
        }catch (IllegalMonitorStateException | InterruptedException e){
            throw new RuntimeException("Monitor error");
        }
    }

    public void queue(Type msg){
        synchronized (BUFFER){
            BUFFER.add(msg);
            BUFFER.notifyAll();
        }
    }

    public abstract void run();
}
