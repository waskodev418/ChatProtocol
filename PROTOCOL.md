Di seguito si trova la descrizione del protocollo utilizzato nella comunicazione di questo progetto java.

Il protocollo in questione utilizza il livello di trasporto TCP dunque ogni pacchetto inviato verrà considerato come
arrivato a destinazione. In altre parole, se il pacchetto non giunge a destinazione non è colpa del protocollo ma del TCP: rifatevela con l'IETF.

Il pacchetto deve essere composto da un header con le seguenti informazioni:
	-> **flag**: un numero intero che indica il tipo di pacchetto
		0 => comunicazione tra client (normale sistema di chat)
		1 => comunicazione speciale del server come, il tipo di comunicazione viene specificato nel payload.
		2 => ping, generico messaggio di controllo della connessione privo di payload 
			 ma che necessita di un'altra risposta ping
		3 => Hello packet, il client invia un pacchetto privo di payload per indicare il suo ID al server.
			 nota: deve essere il primo messaggio della comunicazione altrimenti il server chiude il socket.
		4 => Rude greeting, il client ha un ID che non è valido.
		5 => segnala che il client (o il server) si disconnette, non richiede il payload.
	-> **destination**: ID del client di destinazione
	-> **source**: ID del client mittente

L'ID del server è la parola chiave "@SERVER" in maiuscolo e "@ALL" è per il broadcast. 
Un ID valido non può contentere il carattere "|" e deve essere univoco.