package protocol;

public enum ProtocolConstants {
	
	chatFlag(0),
	systemFlag(1),
	pingFlag(2),
	helloPacketFlag(3),
	rudeGreetingFlag(4),
	disconnectionFlag(5),
	serverID("@SERVER");
	
	private final Object VALORE;
	
	ProtocolConstants(Object valore) {
		this.VALORE = valore;
	}
	
	public Object getValore() {
		return VALORE;
	}
}
