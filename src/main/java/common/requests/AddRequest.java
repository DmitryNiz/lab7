package common.requests;

import common.components.StudyGroup;
import common.utility.User;

public class AddRequest extends Request {
    public final StudyGroup studyGroup;

    public AddRequest(StudyGroup studyGroup, User user) {
        super("add", user);
        this.studyGroup = studyGroup;
    }
}
