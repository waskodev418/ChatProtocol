package protocol;

public interface PacketManager {
	
	String SERVER_ID = (String)ProtocolConstants.serverID.getValore();

    /**
     * Costruire un pacchetto di chat
     *
     * @param destination -> destinazione del messaggio
     * @param source -> la sorgente da cui proviene il messaggio
     * @param payload -> il contenuto del messaggio
     * @return un {@link Packet}
     */
	public static Packet getChatPacket(String destination, String source, String payload) {
		return new Packet((int)ProtocolConstants.chatFlag.getValore(), destination, source, payload);
	}

    /**
     * Costruire un pacchetto per inviare un messaggio di sistema.
     * Utilizzato dal server verso i client e non viceversa
     *
     * @param destination -> destinazione del messaggio
     * @param payload -> il contenuto del messaggio
     * @return un {@link Packet}
     */
    public static Packet getSystemPacket(String destination, String payload){
        return new Packet((int)ProtocolConstants.systemFlag.getValore(), destination, SERVER_ID, payload);
    }

    /**
     * Costruire un pacchetto di tipo Ping utile per mantenere attiva la connessione
     * con il server anche quando non si hanno messaggi da inviare
     *
     * @param destination -> destinazione del messaggio
     * @param source -> la sorgente da cui proviene il messaggio
     * @return un {@link Packet}
     */
	public static Packet getPingPacket(String destination, String source) {
		return new Packet((int)ProtocolConstants.pingFlag.getValore(), destination, source, null);
	}

    /**
     * Costruire un pacchetto di tipo HELLO.
     * Utile per stabilire la connessione con il server.
     *
     * @param source -> la sorgente da cui proviene il messaggio, sarà per il server l'ID del client
     * @return un {@link Packet}
     */
	public static Packet getHelloRequestPacket(String source) {
		return new Packet((int)ProtocolConstants.helloPacketFlag.getValore(), SERVER_ID, source, null);
	}
	public static Packet getHelloDiscoveryPacket(String source) {
		return new Packet((int)ProtocolConstants.helloPacketFlag.getValore(), (String)ProtocolConstants.broadcastID.getValore(), source, null);
	}
	public static Packet getHelloPacket(String destination, String source) {
		return new Packet((int)ProtocolConstants.helloPacketFlag.getValore(), destination, source, null);
	}

    /**
     *  Costruire un pacchetto per esplicare la disconnessione
     *
     * @param destination -> destinazione del messaggio
     * @param source -> la sorgente da cui proviene il messaggio
     * @return un {@link Packet}
     */
	public static Packet getDisconnectionPacket(String destination, String source) {
		return new Packet((int)ProtocolConstants.disconnectionFlag.getValore(), destination, source, null);
	}

    /**
     * Costruire un pacchetto di RUDE GREETING.
     * Il pacchetto viene utilizzato dal per rispondere ad un HELLO errato o assente
     *
     * @param destination -> destinazione del messaggio
     * @return un {@link Packet}
     */
    public static Packet getRudeGreetingPacket(String destination) {
        return new Packet((int)ProtocolConstants.rudeGreetingFlag.getValore(), destination, SERVER_ID, null);
    }
}
