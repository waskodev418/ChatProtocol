package protocol;

public interface ServerPacketManager extends PacketManager {
	
	public default Packet getRudeGreetingPacket(String destination) {
		return new Packet((int)ProtocolConstants.rudeGreetingFlag.getValore(), destination, SERVER_ID, null);
	}
	
	public default Packet getSystemPacket(String clientID, String payload) {
		return new Packet((int)ProtocolConstants.systemFlag.getValore(), clientID, SERVER_ID, payload);
	}
	
	public default Packet getDisconnectionPacket(String source) {
		return new Packet((int)ProtocolConstants.disconnectionFlag.getValore(), source, SERVER_ID, null);
	}
	
	public default Packet getPingPacket(String destination) {
		return new Packet((int)ProtocolConstants.pingFlag.getValore(), destination, SERVER_ID, null);
	}
	
}
