package common.requests;

import common.utility.User;

public class ShowRequest extends Request {
    public ShowRequest(User user) {
        super("show", user);
    }
}
