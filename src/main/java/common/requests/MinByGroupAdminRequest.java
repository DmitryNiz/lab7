package common.requests;

import common.utility.User;

public class MinByGroupAdminRequest extends Request {

    public MinByGroupAdminRequest(User user) {
        super("min_by_group_admin", user);
    }
}
