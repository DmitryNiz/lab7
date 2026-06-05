package server.commands;


import common.components.StudyGroup;
import common.requests.AddIfMaxRequest;
import common.requests.Request;
import common.responses.AddIfMaxResponse;
import common.responses.Response;
import common.utility.User;
import server.utility.CollectionManager;

/**
 * Команда добавляет новый элемент в коллекцию если его Hash больше чем у остальных ее элементов.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class AddIfMax extends CollectionCommand {
    public AddIfMax(CollectionManager collectionManager) {
        super("add_if_max", "добавить новый элемент в коллекцию", collectionManager);
    }

    @Override
    public Response execute(Request request, User user) {
        long startTime = System.nanoTime();
        var addIfMaxRequest = (AddIfMaxRequest) request;
        try {
            if (addIfMaxRequest.studyGroup.getValue() < getCollectionManager().getMaxGroup()) {
                StudyGroup studyGroup = getSdao().addStudyGroupInDBFull(addIfMaxRequest.studyGroup, addIfMaxRequest.user);
                if (studyGroup != null) {
                    getCollectionManager().add(studyGroup);
                    getMetricsManager().success();
                    getMetricsManager().addTime(System.nanoTime() - startTime);
                    return new AddIfMaxResponse(null, studyGroup.getId(), true);
                } else {
                    return new AddIfMaxResponse("Не удалось добавить элемент в базу данных", 0, false);
                }
            }
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new AddIfMaxResponse(null, -1, false);
        } catch (Exception e) {
            getMetricsManager().failure();
            return new AddIfMaxResponse(e.getMessage(), -1, false);
        }
    }
}
