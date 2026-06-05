package client.commands;

import client.network.Client;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.Request;
import common.requests.ShowRequest;
import common.responses.ShowResponse;

import java.io.IOException;


public class Show extends Command {

    public Show(Client client) {
        super("show", "вывести в стандартный поток вывода все элементы коллекции в строковом представлении", client);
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
            Request request = new ShowRequest(getClient().getUser());
            ShowResponse response = (ShowResponse) getClient().sendAndReceiveData(request);
            if (response.error == null) {
                response.collection.forEach(System.out::print);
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
