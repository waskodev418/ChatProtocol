package communicationChannel;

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
            String msg = dequeue();
            write(msg);
        }
    }
}
