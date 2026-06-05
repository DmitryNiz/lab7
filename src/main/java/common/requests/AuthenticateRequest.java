package common.requests;

import common.utility.User;

public class AuthenticateRequest extends Request {
    public AuthenticateRequest(String name, User user) {
        super(name, user);
    }
}
