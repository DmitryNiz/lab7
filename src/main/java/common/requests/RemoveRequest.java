package common.requests;

import common.utility.User;

public class RemoveRequest extends Request {
    public final int id;

    public RemoveRequest(int id, User user) {
        super("remove_by_id", user);
        this.id = id;
    }
}
