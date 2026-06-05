package server.commands;

import common.components.StudyGroup;
import common.requests.Request;
import common.requests.UpdateRequest;
import common.responses.Response;
import common.responses.UpdateResponse;
import common.utility.User;
import server.utility.CollectionManager;


public class Update extends CollectionCommand {
    public Update(CollectionManager collectionManager) {
        super("update", "обновить значение элемента коллекции, id которого равен заданному", collectionManager);
    }

    @Override
    public Response execute(Request request, User user) {
        long startTime = System.nanoTime();
        UpdateRequest updateRequest = (UpdateRequest) request;
        try {
            StudyGroup studyGroup = getSdao().updateStudyGroupInDBFull(updateRequest.id, updateRequest.studyGroup, user);
            if (studyGroup != null) {
                if (studyGroup.getGroupAdmin() != null) {
                    getCollectionManager().getPassportIds().remove(updateRequest.studyGroup.getGroupAdmin().getPassportID());
                }
                getCollectionManager().remove(getCollectionManager().getElementById(updateRequest.id));
                getCollectionManager().add(studyGroup);
                getMetricsManager().success();
                getMetricsManager().addTime(System.nanoTime() - startTime);
                return new UpdateResponse(null);
            } else {
                getMetricsManager().failure();
                return new UpdateResponse("Введено неправильное ID");
            }
        } catch (Exception e) {
            getMetricsManager().failure();
            e.printStackTrace();
            return new UpdateResponse(e.getMessage());
        }
    }
}
