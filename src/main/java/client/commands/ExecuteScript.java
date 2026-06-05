package client.commands;


import client.Runner.Runner;
import client.network.Client;
import common.exceptions.EmptyFileException;
import common.exceptions.ExecuteRecursionException;
import common.exceptions.NotEnoughArgumentsException;
import common.requests.ExecuteScriptRequest;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;


public class ExecuteScript extends Command {
    Set<String> namesSet = new HashSet<>();
    private final Runner runner;

    public ExecuteScript(Client client, Runner runner) {
        super("execute_script", "считать и исполнить скрипт из указанного файла. В скрипте содержатся команды в таком же виде, в котором их вводит пользователь в интерактивном режиме.", client);
        this.runner = runner;
    }

    /**
     * Метод исполнения команды.
     *
     * @param args параметры исполнения (там где нужны).
     */
    @Override
    public void execute(String[] args) {
        Runner.setConsoleMode(false);

        String filePath = args[1].trim();
        File file = new File(filePath);

        try (Scanner scanner = new Scanner(file)) {
            if (!namesSet.isEmpty() && namesSet.contains(filePath)) throw new ExecuteRecursionException();
            namesSet.add(filePath);
            if (args.length != 2) throw new NotEnoughArgumentsException();
            if (!scanner.hasNextLine()) throw new EmptyFileException();
            getClient().sendAndReceiveData(new ExecuteScriptRequest(getClient().getUser()));
            do {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                runner.detectCommand(line, scanner);
            } while (scanner.hasNextLine());
        } catch (EmptyFileException e) {
            System.out.println("Файл пуст");
        } catch (FileNotFoundException e) {
            System.out.println("Нет файла");
        } catch (NoSuchElementException e) {
            System.out.println("Код в файле не полон");
        } catch (ExecuteRecursionException e) {
            System.out.println("Обнаружена рекурсия в файле");
        } catch (NotEnoughArgumentsException e) {
            System.out.println("Неточное число аргументов аргументов");
        } catch (IOException e) {
            System.out.println("Ошибка передачи данных");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        } finally {
            namesSet.remove(file.getAbsolutePath());
            Runner.setConsoleMode(true);
        }
    }
}
