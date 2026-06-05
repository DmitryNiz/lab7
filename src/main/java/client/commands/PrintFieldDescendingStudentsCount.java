package client.commands;

import client.network.Client;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.PrintFieldDescendingStudentsCountRequest;
import common.requests.Request;
import common.responses.PrintFieldDescendingStudentsCountResponse;

import java.io.IOException;


public class PrintFieldDescendingStudentsCount extends Command {

    public PrintFieldDescendingStudentsCount(Client client) {
        super("print_field_descending_students_count", "вывести значения поля studentsCount всех элементов в порядке убывания", client);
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
            Request request = new PrintFieldDescendingStudentsCountRequest(getClient().getUser());
            PrintFieldDescendingStudentsCountResponse response = (PrintFieldDescendingStudentsCountResponse) getClient().sendAndReceiveData(request);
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
