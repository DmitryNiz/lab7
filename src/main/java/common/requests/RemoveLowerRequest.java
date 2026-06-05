package common.requests;

import common.components.StudyGroup;
import common.utility.User;

public class RemoveLowerRequest extends Request {
    public final StudyGroup studyGroup;

    public RemoveLowerRequest(StudyGroup studyGroup, User user) {
        super("remove_lower", user);
        this.studyGroup = studyGroup;
    }
}
