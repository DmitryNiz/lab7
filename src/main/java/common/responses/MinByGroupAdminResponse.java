package common.responses;

import common.components.StudyGroup;

public class MinByGroupAdminResponse extends Response {
    public StudyGroup studyGroup;

    public MinByGroupAdminResponse(String res, StudyGroup studyGroup) {
        super("min_by_group_admin", res);
        this.studyGroup = studyGroup;
    }
}
