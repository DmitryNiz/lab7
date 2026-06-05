package server.commands;

import common.requests.Request;
import common.responses.PrintDescendingResponse;
import common.responses.Response;
import common.utility.User;
import server.utility.CollectionManager;

/**
 * Команда выводит элементы коллекции в порядке убывания.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class PrintDescending extends CollectionCommand {
    public PrintDescending(CollectionManager collectionManager) {
        super("print_descending", "вывести элементы коллекции в порядке убывания", collectionManager);
    }

    @Override
    public Response execute(Request request, User user) {
        long startTime = System.nanoTime();
        try {
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new PrintDescendingResponse(null, getCollectionManager().getSortedByAdminCollection());
        } catch (Exception e) {
            getMetricsManager().failure();
            return new PrintDescendingResponse(e.getMessage(), null);
        }
    }


}
