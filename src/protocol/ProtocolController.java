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

	static boolean isChatPacket(Packet packet) {
		return (packet.getFlag() == (int)ProtocolConstants.chatFlag.getValore());
	}

    static boolean isSystemPacket(Packet packet) {
		return (packet.getFlag() == (int)ProtocolConstants.systemFlag.getValore() 
				&& packet.getSource() == SERVER_ID);
	}

    static boolean isPingPacket(Packet packet) {
		return (packet.getFlag() == (int)ProtocolConstants.pingFlag.getValore());
	}

    static boolean isHelloPacket(Packet packet) {
		return (packet.getFlag() == (int)ProtocolConstants.helloPacketFlag.getValore());
	}
	static boolean isDiscoveryPacket(Packet packet){
		return (isHelloPacket(packet) && packet.getDestination().equals(ProtocolConstants.broadcastID.getValore()));
	}

    static boolean isRudeGreetingPacket(Packet packet) {
		return (packet.getFlag() == (int)ProtocolConstants.rudeGreetingFlag.getValore());
	}

    static boolean isDisconnectionPacket(Packet packet) {
		return (packet.getFlag() == (int)ProtocolConstants.disconnectionFlag.getValore());
	}
}
