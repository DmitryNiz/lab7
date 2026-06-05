package common.requests;

import common.components.StudyGroup;
import common.utility.User;

public class UpdateRequest extends Request {
    public final int id;
    public final StudyGroup studyGroup;

    public UpdateRequest(int id, StudyGroup studyGroup, User user) {
        super("update", user);
        this.id = id;
        this.studyGroup = studyGroup;
    }

}
