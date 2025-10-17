package communicationChannel;

import protocol.ProtocolConstants;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class Writer extends IOCommunication<String>{

	private final PrintWriter WRITER;
    public Writer(Socket socket) throws IOException {
        super(socket);
        WRITER = new PrintWriter(this.SOCKET.getOutputStream(), true);
    }

    public void write(String msg){
        WRITER.println(msg);
    }

    @Override
    public void run() {
        while(!SOCKET.isClosed()){
            //preleva un messaggio dalla sua queue
            String msg = dequeue();
            //inoltra il messaggio al client
            write(msg);
            //controlla se è un pacchetto di disconnessione
            if(Character.getNumericValue(msg.charAt(0))  == (int)ProtocolConstants.disconnectionFlag.getValore()){
                //chiude il socket
                closeSocket();
            }
        }
    }
}
