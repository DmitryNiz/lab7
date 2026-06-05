package common.requests;

import common.utility.User;

public class HistoryRequest extends Request {
    public HistoryRequest(User user) {
        super("history", user);
    }
}
