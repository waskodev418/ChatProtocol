package protocol;

/**
 * Contiene tutte le costanti impiegate per codificare il protocollo
 */
public enum ProtocolConstants {
	
	chatFlag(0),
	systemFlag(1),
	pingFlag(2),
	helloPacketFlag(3),
	rudeGreetingFlag(4),
	disconnectionFlag(5),
    fieldDelimiter("\\|"),
    headerDelimiter("\\|\\|\\|"),
    packetLeasingTime(60000),
    broadcastID("@ALL"),
	serverID("@SERVER");
	
	private final Object VALORE;
	
	ProtocolConstants(Object valore) {
		this.VALORE = valore;
	}
	
	public Object getValore() {
		return VALORE;
	}
}
