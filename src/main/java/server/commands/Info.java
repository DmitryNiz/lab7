package server.commands;


import common.requests.Request;
import common.responses.InfoResponse;
import common.responses.Response;
import common.utility.User;
import server.utility.CollectionManager;

/**
 * Команда выводит общее представление о коллекции элементов.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class Info extends CollectionCommand {

    public Info(CollectionManager collectionManager) {
        super("info", "вывести в стандартный поток вывода информацию о коллекции (тип, дата инициализации, количество элементов и т.д.)", collectionManager);
    }

    @Override
    public Response execute(Request request, User user) {
        long startTime = System.nanoTime();
        try {
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new InfoResponse(null, getCollectionManager().getCollection());
        } catch (Exception e) {
            getMetricsManager().failure();
            return new InfoResponse(e.getMessage(), null);
        }
    }
}
