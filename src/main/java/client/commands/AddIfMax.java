package client.commands;

import client.network.Client;
import common.components.StudyGroup;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.AddRequest;
import common.requests.Request;
import common.responses.AddIfMaxResponse;

import java.io.IOException;

public class AddIfMax extends Command {
    public AddIfMax(Client client) {
        super("add_if_max", "добавить новый элемент в коллекцию", client);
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
            Request request = new AddRequest(new StudyGroup.Builder(getScanner(), getClient()).build(), getClient().getUser());
            AddIfMaxResponse response = (AddIfMaxResponse) getClient().sendAndReceiveData(request);
            if (response.error == null && response.isAdded) {
                System.out.println("В коллекцию был добавлен новый элемент с ID " + response.newId);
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
