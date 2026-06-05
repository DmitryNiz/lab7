package client.commands;

import client.network.Client;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.HistoryRequest;
import common.requests.Request;
import common.responses.HistoryResponse;

import java.io.IOException;

/**
 * Команда выводит 11 последних команд нумерованным списком.
 * Наследуется от Command.
 *
 * @author DmitryNiz
 * @see Command
 */
public class History extends Command {
    private final int MAX_COUNT_OF_COMMANDS = 11;

    public History(Client client) {
        super("history", "вывести последние 11 команд (без их аргументов)", client);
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
            Request request = new HistoryRequest(getClient().getUser());
            HistoryResponse response = (HistoryResponse) getClient().sendAndReceiveData(request);
            if (response.error == null) {
                for (int i = 0; i < MAX_COUNT_OF_COMMANDS; i++) {
                    if (response.history.size() > i) {
                        System.out.println(i + 1 + ":" + response.history.get(i));
                    } else {
                        break;
                    }
                }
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
