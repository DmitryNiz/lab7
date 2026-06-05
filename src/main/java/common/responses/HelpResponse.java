package common.responses;

import java.util.Map;

public class HelpResponse extends Response {
    public final Map<String, String> commands;

    public HelpResponse(String res, Map<String, String> commands) {
        super("history", res);
        this.commands = commands;
    }
}
