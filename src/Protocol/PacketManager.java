package protocol;

public interface PacketManager {
	
	String SERVER_ID = (String)ProtocolConstants.serverID.getValore();
	
	public default Packet getChatPacket(String destination, String source, String payload) {
		return new Packet((int)ProtocolConstants.chatFlag.getValore(), destination, source, payload);
	}
	
	public default Packet getPingPacket(String destination, String source) {
		return new Packet((int)ProtocolConstants.pingFlag.getValore(), destination, source, null);
	}
	
	public default Packet getHelloPacket(String source) {
		return new Packet((int)ProtocolConstants.helloPacketFlag.getValore(), SERVER_ID, source, null);
	}
	
	public default Packet getDisconnectionPacket(String source) {
		return new Packet((int)ProtocolConstants.disconnectionFlag.getValore(), SERVER_ID, source, null);
	}
}
