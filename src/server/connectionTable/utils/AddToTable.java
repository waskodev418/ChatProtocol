package server.connectionTable.utils;

import protocol.exception.ClientIDException;
import server.ServerReader;

/**
 * Questa interfaccia è utile per fare il bind della funzione {@link server.connectionTable.ConnectionTable#addRecord(ServerReader)}
 */
@FunctionalInterface
public interface AddToTable {
    void exec(ServerReader client) throws ClientIDException;
}
