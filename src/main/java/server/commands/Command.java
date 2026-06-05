package server.commands;

import common.requests.Request;
import common.responses.Response;
import common.utility.User;
import server.utility.MetricsManager;

import java.util.Scanner;

/**
 * Абстрактная команда имеющая имя, описание и сканер определяющий ввод
 *
 * @author DmitryNiz
 */
public class Command implements Executable {
    private final String name;
    private final String description;
    private final MetricsManager metricsManager = new MetricsManager();
    private Scanner scanner;

    public Command(String name, String description) {
        this.name = name;
        this.description = description;
    }


    @Override
    public Response execute(Request request, User user) {
        return new Response("command", null);
    }

    /**
     * @return имя команды
     */
    public String getName() {
        return this.name;
    }

    /**
     * @return описание команды
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * @return сканер
     */
    public Scanner getScanner() {
        return scanner;
    }

    /**
     * Устанавливает сканер с которого будет считываться ввод.
     *
     * @param scanner сканер для считывания ввода
     */
    public void setScanner(Scanner scanner) {
        this.scanner = scanner;
    }

    public MetricsManager getMetricsManager() {
        return metricsManager;
    }

}
