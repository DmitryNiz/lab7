package server.commands;


import common.components.StudyGroup;
import common.requests.Request;
import common.responses.ClearResponse;
import common.responses.Response;
import common.utility.User;
import server.utility.CollectionManager;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * Команда удаляющая все элементы из коллекции.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class Clear extends CollectionCommand {

    public Clear(CollectionManager collectionManager) {
        super("clear", "очистить коллекцию", collectionManager);
    }

    @Override
    public Response execute(Request request, User user) {
        long startTime = System.nanoTime();
        try {
            List<Integer> list = getSdao().clearGroupsInDB(user);
            if (list != null) {
                getCollectionManager().clear(list);
                getMetricsManager().success();
                getMetricsManager().addTime(System.nanoTime() - startTime);
                return new ClearResponse(null);
            }
            return new ClearResponse("ошибка удаления из базы");
        } catch (Exception e) {
            getMetricsManager().failure();
            return new ClearResponse(e.getMessage());
        }
    }
}
