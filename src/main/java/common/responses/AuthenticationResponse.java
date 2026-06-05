package common.responses;

import common.utility.User;

public class AuthenticationResponse extends Response {
    public final User user;

    public AuthenticationResponse(String res, User user) {
        super("clear", res);
        this.user = user;
    }
}
