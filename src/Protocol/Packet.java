package Protocol;

public class Packet {

    private int flag;
    private String destination;
    private String source;

    private String payload;

    public Packet(int flag, String destination, String source, String payload){
        this.flag = flag;
        this.destination = destination;
        this.source = source;
        this.payload = payload;
    }

    public int getFlag() {
        return flag;
    }

    public String getDestination() {
        return destination;
    }

    public String getSource() {
        return source;
    }

    public String getPayload() {
        return payload;
    }
}
