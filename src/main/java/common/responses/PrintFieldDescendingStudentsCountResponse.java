package common.responses;

import java.util.List;

public class PrintFieldDescendingStudentsCountResponse extends Response {
    public List<Integer> collection;

    public PrintFieldDescendingStudentsCountResponse(String res, List<Integer> collection) {
        super("print_descending", res);
        this.collection = collection;
    }
}
