package server.connectionTable.utils;
import server.ServerReader;

/**
 * Questa interfaccia è utile per fare il bind della funzione {@link server.connectionTable.ConnectionTable#removeRecord(String)}
 */
@FunctionalInterface
public interface RemoveFromTable {
    public void exec(String userID);
}
