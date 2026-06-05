package common.requests;

import common.utility.User;

public class PrintDescendingRequest extends Request {
    public PrintDescendingRequest(User user) {
        super("print_descending", user);
    }
}
