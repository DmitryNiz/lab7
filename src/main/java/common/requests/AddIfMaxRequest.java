package common.requests;

import common.components.StudyGroup;
import common.utility.User;

public class AddIfMaxRequest extends Request {
    public final StudyGroup studyGroup;

    public AddIfMaxRequest(StudyGroup studyGroup, User user) {
        super("add", user);
        this.studyGroup = studyGroup;
    }
}
