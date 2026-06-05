package client.commands;

import client.network.Client;
import common.components.StudyGroup;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.AddRequest;
import common.requests.Request;
import common.responses.AddResponse;

import java.io.IOException;


public class Add extends Command {

    public Add(Client client) {
        super("add", "добавить новый элемент в коллекцию", client);
    }


    @Override
    public void execute(String[] args) throws IOException {
        try {
            if (args.length != 1) throw new NotEnoughArgumentsException();
            StudyGroup studyGroup = new StudyGroup.Builder(getScanner(), getClient()).build();
            Request request = new AddRequest(studyGroup, getClient().getUser());
            AddResponse response = (AddResponse) getClient().sendAndReceiveData(request);
            if (response.error == null) {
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
