package server.commands;

import common.requests.Request;
import common.responses.PrintFieldDescendingStudentsCountResponse;
import common.responses.Response;
import common.utility.User;
import server.utility.CollectionManager;

/**
 * Команда выводит значения поля studentsCount всех элементов в порядке убывания.
 * Наследуется от CollectionCommand.
 *
 * @author DmitryNiz
 * @see CollectionCommand
 */
public class PrintFieldDescendingStudentsCount extends CollectionCommand {

    public PrintFieldDescendingStudentsCount(CollectionManager collectionManager) {
        super("print_field_descending_students_count", "вывести значения поля studentsCount всех элементов в порядке убывания", collectionManager);
    }

    @Override
    public Response execute(Request request, User user) {
        long startTime = System.nanoTime();
        try {
            getMetricsManager().success();
            getMetricsManager().addTime(System.nanoTime() - startTime);
            return new PrintFieldDescendingStudentsCountResponse(null, getCollectionManager().getSortedCollection());
        } catch (Exception e) {
            getMetricsManager().failure();
            return new PrintFieldDescendingStudentsCountResponse(e.getMessage(), null);
        }
    }
}
