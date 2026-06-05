package common.requests;

import common.utility.User;

public class ExecuteScriptRequest extends Request {
    public ExecuteScriptRequest(User user) {
        super("execute_script", user);
    }
}
