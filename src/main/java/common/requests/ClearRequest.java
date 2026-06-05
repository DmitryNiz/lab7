package common.requests;

import common.utility.User;

public class ClearRequest extends Request {
    public ClearRequest(User user) {
        super("clear", user);
    }
}
