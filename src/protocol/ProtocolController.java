package protocol;

public interface ProtocolController {
	
	String SERVER_ID = (String)ProtocolConstants.serverID.getValore();
	
	static boolean isIDValid(String ID) {
		if(ID.contains("\\|") || ID.isBlank() || ID.equals(SERVER_ID)) {
			return false;
		}
		return true;
	}
	
	default boolean isPacketForMe(Packet packet, String myID) {
		return (packet.getDestination().equals(myID));
	}

	default boolean isChatPacket(Packet packet) {
		return (packet.getFlag() == (int)ProtocolConstants.chatFlag.getValore());
	}
	
	default boolean isSystemPacket(Packet packet) {
		return (packet.getFlag() == (int)ProtocolConstants.systemFlag.getValore() 
				&& packet.getSource() == SERVER_ID);
	}
	
	default boolean isPingPacket(Packet packet) {
		return (packet.getFlag() == (int)ProtocolConstants.pingFlag.getValore());
	}
	
	default boolean isHelloRequest(Packet packet) {
		return (packet.getFlag() == (int)ProtocolConstants.helloPacketFlag.getValore());
	}

    default boolean isRudeGreetingPacket(Packet packet) {
		return (packet.getFlag() == (int)ProtocolConstants.rudeGreetingFlag.getValore());
	}
	
	default boolean isDisconnectionPacket(Packet packet) {
		return (packet.getFlag() == (int)ProtocolConstants.disconnectionFlag.getValore());
	}
}
