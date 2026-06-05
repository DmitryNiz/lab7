package server.commands;


import common.components.StudyGroup;
import common.requests.AddRequest;
import common.requests.Request;
import common.responses.AddResponse;
import common.responses.Response;
import common.utility.User;
import server.utility.CollectionManager;

/**
 * Команда добавляет новый элемент в коллекцию.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class Add extends CollectionCommand {

    public Add(CollectionManager collectionManager) {
        super("add", "добавить новый элемент в коллекцию", collectionManager);
    }


    @Override
    public Response execute(Request request, User user) {
        long startTime = System.nanoTime();
        var addRequest = (AddRequest) request;
        try {
            StudyGroup studyGroup = getSdao().addStudyGroupInDBFull(addRequest.studyGroup, addRequest.user);
            if (studyGroup != null) {
                var newId = studyGroup.getId();
                getCollectionManager().add(studyGroup);
                getMetricsManager().success();
                getMetricsManager().addTime(System.nanoTime() - startTime);
                return new AddResponse(null, newId);
            } else {
                return new AddResponse("Не удалось добавить элемент в базу данных", 0);
            }
        } catch (Exception e) {
            getMetricsManager().failure();
            return new AddResponse(e.getMessage(), -1);
        }
    }
}
