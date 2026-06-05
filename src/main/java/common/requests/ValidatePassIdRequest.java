package common.requests;

import common.utility.User;

public class ValidatePassIdRequest extends Request {
    public ValidatePassIdRequest(User user) {
        super("VALIDATE", user);

    }
}
