package client.commands;


import client.network.Client;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.ClearRequest;
import common.requests.Request;
import common.responses.ClearResponse;

import java.io.IOException;


public class Clear extends Command {

    public Clear(Client client) {
        super("clear", "очистить коллекцию", client);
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
            Request request = new ClearRequest(getClient().getUser());
            ClearResponse response = (ClearResponse) getClient().sendAndReceiveData(request);
            if (response.error == null) {
                System.out.println("Коллекция очищена");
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
