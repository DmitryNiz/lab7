package server.commands;

import common.requests.RemoveRequest;
import common.requests.Request;
import common.responses.RemoveResponse;
import common.responses.Response;
import common.utility.User;
import server.utility.CollectionManager;


public class Remove extends CollectionCommand {
    public Remove(CollectionManager collectionManager) {
        super("remove_by_id", "удалить элемент из коллекции по его id", collectionManager);
    }


    @Override
    public Response execute(Request request, User user) {
        long startTime = System.nanoTime();
        var removeRequest = (RemoveRequest) request;
        try {
            int id = getSdao().deleteGroupInDB(removeRequest.id, user);
            if (id != -1) {
                getCollectionManager().remove(getCollectionManager().getElementById(removeRequest.id));
                if (getCollectionManager().getElementById(removeRequest.id).getGroupAdmin() != null) {
                    getCollectionManager().getPassportIds().remove(getCollectionManager().getElementById(removeRequest.id).getGroupAdmin().getPassportID());
                }
                getMetricsManager().success();
                getMetricsManager().addTime(System.nanoTime() - startTime);
                return new RemoveResponse(null);
            } else {
                return new RemoveResponse("Введено неправильное ID");
            }
        } catch (Exception e) {
            getMetricsManager().failure();
            return new RemoveResponse(e.getMessage());
        }
    }
}
