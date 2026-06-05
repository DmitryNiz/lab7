package server.utility;

import common.requests.Request;
import common.responses.Response;
import common.utility.User;
import server.commands.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Класс управляющий командами.
 *
 * @author DmitryNiz
 */
public class CommandManager {
    private final Map<String, Command> commands = new HashMap<>();
    private final List<String> History = new ArrayList<>();
    private final CollectionManager collectionManager = new CollectionManager();

    public CommandManager() {
        commands.put("help", new Help(this));
        commands.put("history", new History(this));
        commands.put("add", new Add(collectionManager));
        commands.put("show", new Show(collectionManager));
        commands.put("info", new Info(collectionManager));
        commands.put("remove_by_id", new Remove(collectionManager));
        commands.put("remove_lower", new RemoveLower(collectionManager));
        commands.put("clear", new Clear(collectionManager));
        commands.put("update", new Update(collectionManager));
        commands.put("min_by_group_admin", new MinByGroupAdmin(collectionManager));
        commands.put("print_field_descending_students_count", new PrintFieldDescendingStudentsCount(collectionManager));
        commands.put("print_descending", new PrintDescending(collectionManager));
        commands.put("add_if_max", new AddIfMax(collectionManager));
        commands.put("log_in", new LogIn(collectionManager));
        commands.put("sing_up", new Register(collectionManager));
        commands.put("execute_script", new ExecuteScript());
    }

    public Response detectCommand(Request request, User user) {
        Command command = commands.get(request.name);
        History.add(command.getName());
        return command.execute(request, user);

    }

    /**
     * @return карта всех доступных команд
     */
    public Map<String, Command> getCommands() {
        return commands;
    }

    /**
     * @return список названий выполненных команд
     */
    public List<String> getHistory() {
        return History;
    }

}
