package client.commands;


import client.network.Client;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.InfoRequest;
import common.requests.Request;
import common.responses.InfoResponse;

import java.io.IOException;

public class Info extends Command {

    public Info(Client client) {
        super("info", "вывести в стандартный поток вывода информацию о коллекции (тип, дата инициализации, количество элементов и т.д.)", client);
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
            Request request = new InfoRequest(getClient().getUser());
            InfoResponse response = (InfoResponse) getClient().sendAndReceiveData(request);
            if (response.error == null) {
                System.out.println("=== Информация о коллекции ===");
                System.out.println("Имя коллекции: " + "Group");
                System.out.println("Тип коллекции: " + response.collection.getClass().getSimpleName());
                System.out.println("Размер: " + response.collection.size());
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
