package server.commands;

import common.requests.Request;
import common.responses.HistoryResponse;
import common.responses.Response;
import common.utility.User;
import server.utility.CommandManager;

/**
 * Команда выводит 11 последних команд нумерованным списком.
 * Наследуется от Command.
 *
 * @author DmitryNiz
 * @see Command
 */
public class History extends Command {
    private final CommandManager commandManager;

    public History(CommandManager commandManager) {
        super("history", "вывести последние 11 команд (без их аргументов)");
        this.commandManager = commandManager;
    }

    @Override
    public Response execute(Request request, User user) {
        long startTime = System.nanoTime();
        try {
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new HistoryResponse(null, commandManager.getHistory());
        } catch (Exception e) {
            getMetricsManager().failure();
            return new HistoryResponse(e.getMessage(), null);
        }
    }
}
