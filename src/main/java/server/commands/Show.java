package server.commands;

import common.requests.Request;
import common.responses.Response;
import common.responses.ShowResponse;
import common.utility.User;
import server.utility.CollectionManager;

/**
 * Команда выводит строковое представление всех элементов коллекции.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class Show extends CollectionCommand {

    public Show(CollectionManager collectionManager) {
        super("show", "вывести в стандартный поток вывода все элементы коллекции в строковом представлении", collectionManager);
    }

    @Override
    public Response execute(Request request, User user) {
        long startTime = System.nanoTime();
        try {
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new ShowResponse(null, getCollectionManager().getCollection());
        } catch (Exception e) {
            getMetricsManager().failure();
            return new ShowResponse(e.getMessage(), null);
        }
    }
}
