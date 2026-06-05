package client.Runner;

import client.commands.*;
import client.network.Client;
import common.exceptions.NotEnoughArgumentsException;
import common.exceptions.ThereIsNoCommandException;
import common.requests.AuthenticateRequest;
import common.responses.AuthenticationResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Главный класс приложения, управляющий циклом выполнения команд.
 * Отвечает за чтение пользовательского ввода и запуск соответствующих команд.
 */
public class Runner {
    private static final Scanner scanner = new Scanner(System.in);
    private static boolean exitParameter = false;
    private static boolean authenticated = false;
    private static boolean consoleMode = true;
    private final Map<String, Command> commands;
    private final Client client;


    public Runner(Client network) {
        this.client = network;
        this.commands = new HashMap<>();
        commands.put("help", new Help(client));
        commands.put("exit", new Exit(client));
        commands.put("history", new History(client));
        commands.put("add", new Add(client));
        commands.put("show", new Show(client));
        commands.put("info", new Info(client));
        commands.put("remove_by_id", new Remove(client));
        commands.put("remove_lower", new RemoveLower(client));
        commands.put("clear", new Clear(client));
        commands.put("update", new Update(client));
        commands.put("min_by_group_admin", new MinByGroupAdmin(client));
        commands.put("print_field_descending_students_count", new PrintFieldDescendingStudentsCount(client));
        commands.put("print_descending", new PrintDescending(client));
        commands.put("execute_script", new ExecuteScript(client, this));
        commands.put("add_if_max", new AddIfMax(client));

    }

    /**
     * Устанавливает флаг завершения программы
     */
    public static void setExitParameterTrue() {
        exitParameter = true;
    }

    /**
     * @return глобальный сканер
     */
    public static Scanner getScanner() {
        return scanner;
    }

    /**
     * @return true если консольный режим
     */
    public static boolean getConsoleMode() {
        return consoleMode;
    }

    /**
     * @param consoleMode режим работы
     */
    public static void setConsoleMode(boolean consoleMode) {
        Runner.consoleMode = consoleMode;
    }

    /**
     * Запускает основной цикл обработки команд в консольном режиме.
     * Обрабатывает различные исключения при вводе команд.
     */
    public void ConsoleMode() throws InterruptedException {
        try {
            authenticate();
            while (!exitParameter) {
                try {
                    System.out.print("Введите команду:");
                    detectCommand(scanner.nextLine().trim(), scanner);
                } catch (ThereIsNoCommandException e) {
                    if (consoleMode) {
                        System.out.println("Нет такой команды");
                    }
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            //ignore
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void detectCommand(String pattern, Scanner scanner) throws ThereIsNoCommandException, NotEnoughArgumentsException, IOException {
        String[] args = pattern.split(" +");
        String commandName = args[0];
        if (!commands.containsKey(commandName)) throw new ThereIsNoCommandException();
        commands.get(commandName).setScanner(scanner);
        commands.get(commandName).execute(args);
    }

    private void authenticate() throws ClassNotFoundException {
        while (!authenticated) {
            try {
                System.out.print("1. Вход\n2. Регистрация\n3. Выход из приложения\nВыбор: ");
                String line = scanner.nextLine().trim();
                switch (line) {
                    case "2" -> {
                        System.out.print("Введите логин: ");
                        client.getUser().setName(scanner.nextLine().trim());
                        System.out.print("Введите пароль: ");
                        client.getUser().setPassword(scanner.nextLine().trim());
                        AuthenticationResponse response = (AuthenticationResponse) client.sendAndReceiveData(new AuthenticateRequest("sing_up", client.getUser()));
                        if (response.error == null) {
                            client.setUser(response.user);
                            authenticated = true;
                            System.out.println("Пользователь успешно зарегистрирован");
                        } else {
                            System.out.println(response.error);
                        }
                    }
                    case "1" -> {
                        System.out.print("Введите логин: ");
                        client.getUser().setName(scanner.nextLine().trim());
                        System.out.print("Введите пароль: ");
                        client.getUser().setPassword(scanner.nextLine().trim());
                        AuthenticationResponse response = (AuthenticationResponse) client.sendAndReceiveData(new AuthenticateRequest("log_in", client.getUser()));
                        if (response.error == null) {
                            client.setUser(response.user);
                            authenticated = true;
                            System.out.println("Вы успешно вошли в аккаунт");
                        } else {
                            System.out.println(response.error);
                        }
                    }
                    case "3" -> {
                        commands.get("exit").execute(new String[]{"1"});
                        return;
                    }
                }
            } catch (IOException e) {
                System.out.println("Ошибка сервера: " + e.getMessage());
            }
        }
    }
}