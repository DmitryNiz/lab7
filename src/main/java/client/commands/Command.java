package client.commands;

import client.network.Client;

import java.io.IOException;
import java.util.Scanner;

/**
 * Абстрактная команда имеющая имя, описание и сканер определяющий ввод
 *
 * @author DmitryNiz
 */
public class Command implements Executable {
    private final String name;
    private final String description;
    private final Client client;
    private Scanner scanner;

    public Command(String name, String description, Client client) {
        this.name = name;
        this.description = description;
        this.client = client;
    }

    /**
     * Метод исполнения команды.
     *
     * @param args параметры исполнения (там где нужны).
     */
    @Override
    public void execute(String[] args) throws IOException {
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

    public Client getClient() {
        return client;
    }
}
