package protocol;

public interface PacketManager {
	
	String SERVER_ID = (String)ProtocolConstants.serverID.getValore();
	
	public static Packet getChatPacket(String destination, String source, String payload) {
		return new Packet((int)ProtocolConstants.chatFlag.getValore(), destination, source, payload);
	}
	
	public static Packet getPingPacket(String destination, String source) {
		return new Packet((int)ProtocolConstants.pingFlag.getValore(), destination, source, null);
	}
	
	public static Packet getHelloPacket(String source) {
		return new Packet((int)ProtocolConstants.helloPacketFlag.getValore(), SERVER_ID, source, null);
	}
	
	public static Packet getDisconnectionPacket(String source) {
		return new Packet((int)ProtocolConstants.disconnectionFlag.getValore(), SERVER_ID, source, null);
	}
}
