package client.commands;

import client.network.Client;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.HelpRequest;
import common.requests.Request;
import common.responses.HelpResponse;

import java.io.IOException;

/**
 * Команда выводящая имя и описание всех команд.
 * Наследуется от Command.
 *
 * @author DmitryNiz
 * @see Command
 */
public class Help extends Command {

    public Help(Client client) {
        super("help", "вывести справку по доступным командам", client);
    }

    /**
     * Метод исполнения команды.
     *
     * @param args параметры исполнения (там где нужны).
     */
    @Override
    public void execute(String[] args) throws IOException {
        try {
            if (args.length != 1) throw new NotEnoughArgumentsException();
            Request request = new HelpRequest(getClient().getUser());
            HelpResponse response = (HelpResponse) getClient().sendAndReceiveData(request);
            if (response.error == null) {
                response.commands.forEach((key, element) -> {
                    System.out.println(key + " : " + element);
                });
            } else {
                System.out.println(response.error);
            }
        } catch (NotEnoughArgumentsException e) {
            System.out.println("Неточное число аргументов аргументов");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
