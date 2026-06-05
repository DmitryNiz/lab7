package client.commands;

import java.io.IOException;

/**
 * интерфейс для всех комманд
 *
 * @author DmitryNiz
 */
public interface Executable {
    /**
     * Метод исполнения команды.
     *
     * @param args параметры исполнения (там где нужны).
     */
    void execute(String[] args) throws IOException;
}
