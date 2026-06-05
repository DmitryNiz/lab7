package common.requests;

import common.utility.User;

public class PrintFieldDescendingStudentsCountRequest extends Request {
    public PrintFieldDescendingStudentsCountRequest(User user) {
        super("print_field_descending_students_count", user);
    }
}
