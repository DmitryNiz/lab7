package server.commands;

import common.requests.Request;
import common.responses.MinByGroupAdminResponse;
import common.responses.Response;
import common.utility.User;
import server.utility.CollectionManager;


/**
 * Команда выводит строковое представление объекта Hash поля groupAdmin которого наименьший,
 * не учитывая элементы, где поле groupAdmin null.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class MinByGroupAdmin extends CollectionCommand {

    public MinByGroupAdmin(CollectionManager collectionManager) {
        super("min_by_group_admin", "вывести любой объект из коллекции, значение поля groupAdmin которого является минимальным", collectionManager);
    }


    @Override
    public Response execute(Request request, User user) {
        long startTime = System.nanoTime();
        try {
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new MinByGroupAdminResponse(null, getCollectionManager().getGroupByMinAdmin());
        } catch (Exception e) {
            getMetricsManager().failure();
            return new MinByGroupAdminResponse(e.getMessage(), null);
        }
    }

}




