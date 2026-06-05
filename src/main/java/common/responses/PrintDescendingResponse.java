package common.responses;

import common.components.StudyGroup;

import java.util.List;


public class PrintDescendingResponse extends Response {
    public List<StudyGroup> collection;

    public PrintDescendingResponse(String res, List<StudyGroup> collection) {
        super("print_descending", res);
        this.collection = collection;
    }
}
