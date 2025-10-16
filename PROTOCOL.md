# 📡 Specifiche del protocollo

Di seguito si trova la descrizione del **protocollo di comunicazione** utilizzato in questo progetto Java.

Il protocollo si basa sul livello di trasporto **TCP**, dunque ogni pacchetto inviato è garantito come consegnato correttamente (*affidabilità garantita da TCP*).
> ⚠ Se un pacchetto non arriva, **non è colpa del protocollo**, ma di TCP: prendetevela con l’IETF.

---

##  Header del pacchetto

Ogni pacchetto è composto da un **header** con le seguenti informazioni:

###  `flag` (intero): tipo di pacchetto

| Flag | Nome           | Descrizione                                                                                                  |
|------|----------------|--------------------------------------------------------------------------------------------------------------|
| `0`  | `Chat`         | Messaggio di chat standard tra client                                                                        |
| `1`  | `Sysmsg`       | Messaggio speciale inviato dal server (il significato è nel payload)                                         |
| `2`  | `Ping`         | Messaggio di controllo (senza payload), richiede risposta con altro `Ping` e resetta il `leasing count` [^1] |
| `3`  | `Hello`        | Messaggio iniziale del client per identificarsi (obbligatorio all'avvio)                                     |
| `4`  | `Rude greeting`| Il client ha fornito un ID **non valido**                                                                    |
| `5`  | `Disconnect`   | Segnala la disconnessione di un client o del server (senza payload)                                          |

[^1]: il server tiene conto del numero dei pacchetti inviati dal client e se ne riceve 10 messaggi senza un ping intermedio allora chiude la connessione

>  **Nota:** Il pacchetto `Hello` deve essere **il primo messaggio** inviato dal client, altrimenti il server **chiude il socket**.

---

###  `destination` (stringa): ID del destinatario

- Identificatore del client a cui è destinato il pacchetto.
- Per inviare un messaggio **a tutti**, usare `@ALL`.
- Per inviare al **server**, usare `@SERVER`.

###  `source` (stringa): ID del mittente

- Identificatore del client che ha inviato il pacchetto.
- Gli ID sono case-sensitive

> ️ Un ID **valido**:
> - Non può contenere il carattere `|`
> - Deve essere **univoco**

---

## Formato serializzato del pacchetto
> # <p align="center">  `flag` | `destination` | `source` ||| `payload` </p>

---