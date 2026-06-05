package server.commands;


import common.requests.Request;
import common.responses.HelpResponse;
import common.responses.Response;
import common.utility.User;
import server.utility.CommandManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Команда выводящая имя и описание всех команд.
 * Наследуется от Command.
 *
 * @author DmitryNiz
 * @see client.commands.Command
 */
public class Help extends Command {
    private final CommandManager commandManager;

    public Help(CommandManager commandManager) {
        super("help", "вывести справку по доступным командам");
        this.commandManager = commandManager;
    }

    @Override
    public Response execute(Request request, User user) {
        long startTime = System.nanoTime();
        try {
            Map<String, String> map = getMapOfCommands();
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new HelpResponse(null, map);
        } catch (Exception e) {
            getMetricsManager().failure();
            return new HelpResponse(e.getMessage(), null);
        }
    }

    private Map<String, String> getMapOfCommands() {
        Map<String, String> map = new HashMap<>();
        commandManager.getCommands().forEach((key, element) -> {
            if (!key.equals("log_in") && !key.equals("sign_up")) {
                map.put(element.getName(), element.getDescription());
            }
        });
        return map;
    }
}
