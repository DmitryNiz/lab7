package common.responses;

import common.components.StudyGroup;

import java.util.Set;

public class InfoResponse extends Response {
    public Set<StudyGroup> collection;

    public InfoResponse(String res, Set<StudyGroup> collection) {
        super("info", res);
        this.collection = collection;
    }
}
