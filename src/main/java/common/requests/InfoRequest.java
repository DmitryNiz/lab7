package common.requests;

import common.utility.User;

public class InfoRequest extends Request {
    public InfoRequest(User user) {
        super("info", user);
    }
}
