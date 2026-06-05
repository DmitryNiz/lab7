package client.commands;


import client.network.Client;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.PrintDescendingRequest;
import common.requests.Request;
import common.responses.PrintDescendingResponse;

import java.io.IOException;


public class PrintDescending extends Command {
    public PrintDescending(Client client) {
        super("print_descending", "вывести элементы коллекции в порядке убывания", client);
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
            Request request = new PrintDescendingRequest(getClient().getUser());
            PrintDescendingResponse response = (PrintDescendingResponse) getClient().sendAndReceiveData(request);
            if (response.error == null) {
                response.collection.forEach(System.out::println);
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
