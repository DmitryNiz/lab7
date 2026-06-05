package common.responses;

import common.components.StudyGroup;

import java.util.Set;

public class ShowResponse extends Response {
    public Set<StudyGroup> collection;

    public ShowResponse(String res, Set<StudyGroup> collection) {
        super("info", res);
        this.collection = collection;
    }
}
