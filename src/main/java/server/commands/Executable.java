package server.commands;

import common.requests.Request;
import common.responses.Response;
import common.utility.User;

/**
 * интерфейс для всех комманд
 *
 * @author DmitryNiz
 */
public interface Executable {
    /**
     * Метод исполнения команды.
     *
     * @param request .
     * @param user
     */
    Response execute(Request request, User user);
}
