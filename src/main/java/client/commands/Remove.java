package client.commands;

import client.network.Client;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.RemoveRequest;
import common.requests.Request;
import common.responses.RemoveResponse;

import java.io.IOException;


public class Remove extends Command {
    public Remove(Client client) {
        super("remove_by_id", "удалить элемент из коллекции по его id", client);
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
            Request request = new RemoveRequest(Integer.parseInt(args[1]), getClient().getUser());
            RemoveResponse response = (RemoveResponse) getClient().sendAndReceiveData(request);
            if (response.error == null) {
                System.out.println("элемент удален");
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
