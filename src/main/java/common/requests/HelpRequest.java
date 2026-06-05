package common.requests;

import common.utility.User;

public class HelpRequest extends Request {
    public HelpRequest(User user) {
        super("help", user);
    }
}
