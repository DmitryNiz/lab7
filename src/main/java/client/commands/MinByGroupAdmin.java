package client.commands;


import client.network.Client;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.MinByGroupAdminRequest;
import common.requests.Request;
import common.responses.MinByGroupAdminResponse;

import java.io.IOException;


public class MinByGroupAdmin extends Command {

    public MinByGroupAdmin(Client client) {
        super("min_by_group_admin", "вывести любой объект из коллекции, значение поля groupAdmin которого является минимальным", client);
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
            Request request = new MinByGroupAdminRequest(getClient().getUser());
            MinByGroupAdminResponse response = (MinByGroupAdminResponse) getClient().sendAndReceiveData(request);
            if (response.error == null) {
                System.out.println(response.studyGroup);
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
