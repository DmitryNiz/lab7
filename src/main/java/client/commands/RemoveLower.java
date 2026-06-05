package client.commands;

import client.network.Client;
import common.components.StudyGroup;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.RemoveLowerRequest;
import common.requests.Request;
import common.responses.RemoveLowerResponse;

import java.io.IOException;


public class RemoveLower extends Command {
    public RemoveLower(Client client) {
        super("remove_lower", "удалить из коллекции все элементы, меньшие, чем заданный", client);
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
            StudyGroup givenElement = new StudyGroup.Builder(getScanner(), getClient()).build();
            Request request = new RemoveLowerRequest(givenElement, getClient().getUser());
            RemoveLowerResponse response = (RemoveLowerResponse) getClient().sendAndReceiveData(request);
            if (response.error == null) {
                System.out.println("элементы удален");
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