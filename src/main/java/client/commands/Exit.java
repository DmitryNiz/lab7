package client.commands;


import client.Runner.Runner;
import client.network.Client;
import common.exceptions.NotEnoughArgumentsException;

/**
 * Команда прекращающая работу программы.
 * Наследуется от Command.
 *
 * @author DmitryNiz
 * @see Command
 */
public class Exit extends Command {

    public Exit(Client client) {
        super("exit", "завершить программу (без сохранения в файл)", client);
    }

    /**
     * Метод исполнения команды.
     *
     * @param args параметры исполнения (там где нужны).
     */
    @Override
    public void execute(String[] args) {
        try {
            if (args.length != 1) throw new NotEnoughArgumentsException();
        } catch (NotEnoughArgumentsException e) {
            System.out.println("Неточное число аргументов аргументов");
        } finally {
            Runner.setExitParameterTrue();
        }
    }
}
