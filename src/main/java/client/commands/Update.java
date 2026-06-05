package client.commands;


import client.network.Client;
import common.components.StudyGroup;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.Request;
import common.requests.UpdateRequest;
import common.responses.UpdateResponse;

import java.io.IOException;


public class Update extends Command {
    public Update(Client client) {
        super("update", "обновить значение элемента коллекции, id которого равен заданному", client);
    }

    /**
     * Метод исполнения команды.
     *
     * @param args параметры исполнения (там где нужны).
     */
    @Override
    public void execute(String[] args) throws IOException {
        try {
            if (args.length != 2) throw new NotEnoughArgumentsException();
            int arg = Integer.parseInt(args[1]);
            Request request = new UpdateRequest(arg, new StudyGroup.Builder(getScanner(), getClient()).build(), getClient().getUser());
            UpdateResponse response = (UpdateResponse) getClient().sendAndReceiveData(request);
            if (response.error == null) {
                System.out.println("В коллекции был обновлён элемент с ID " + arg);
            } else {
                System.out.println(response.error);
            }
        } catch (NotEnoughArgumentsException e) {
            System.out.println("Неточное число аргументов аргументов");
        } catch (NumberFormatException e) {
            System.out.println("Неправильный тип данных!");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
