package protocol;

import protocol.exception.NotPacketException;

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
    
    public Packet(String packet){
		try {
	    	String[] array = packet.split((String)ProtocolConstants.headerDelimiter.getValore());
	    	String[] header = array[0].split((String)ProtocolConstants.fieldDelimiter.getValore());
	   
	    	this.flag = Integer.parseInt(header[0]);
	    	this.destination = header[1];
	    	this.source = header[2];
	    	this.payload = (flag < 2) ? array[1] : null;
	    	
	    	
    	}catch(Exception e) {
    		throw new NotPacketException();
    	}
		
		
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
    
    public String toString() {
    	return "" + this.flag + "|" + this.destination + "|" + this.source + "|||" +
                ((this.payload != null) ? ( this.payload.replace("|", "/")) : "");
    }
}
