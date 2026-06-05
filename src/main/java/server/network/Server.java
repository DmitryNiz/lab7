package server.network;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import server.database.DBManager;
import server.utility.CommandManager;

import java.net.BindException;
import java.net.PortUnreachableException;
import java.net.SocketException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Server {
    private static final Logger log = LoggerFactory.getLogger(Server.class);
    private static final int DEFAULT_PORT = 8888;
    private static boolean isNormalExit = false;


    public static void main(String[] args) {
        try {
            int serverPort;

            String port = System.getenv("PORT");

            DBManager.getInstance();

            if (port == null || port.isEmpty()) {
                log.warn("Используется дефолтный порт");
                serverPort = DEFAULT_PORT;
            } else {
                serverPort = Integer.parseInt(port);
            }

            CommandManager commandManager = new CommandManager();

            Runtime.getRuntime().addShutdownHook(
                    new Thread(() -> {
                        if (!isNormalExit) {
                            log.warn("сервер принудительно завершил работу");
                        }
                    })
            );

            new Thread(() -> {
                Scanner scanner = new Scanner(System.in);
                try {
                    while (true) {
                        System.out.print("Введите команду:");
                        String command = scanner.nextLine().trim();
                        switch (command) {
                            case "exit" -> {
                                log.info("завершение работы сервера");
                                isNormalExit = true;
                                System.exit(0);
                            }
                            default -> System.out.println("Неизвестная команда сервера");
                        }
                    }
                } catch (NoSuchElementException e) {
                    System.out.println("завершение работы сервера");
                    System.exit(0);
                }
            }).start();

            UDPServer server = new UDPServer(commandManager, serverPort);

            server.run();

        } catch (BindException e) {
            log.error("порт занят");
        } catch (PortUnreachableException e) {
            log.warn("Клиент отключился");
        } catch (SocketException e) {
            log.error("ошибка при открытии сокета");
        } catch (Exception e) {
            log.error("Критическая ошибка сервера " + e.getMessage());
        }
    }
}
