package client.network;

import client.Runner.Runner;

import java.net.SocketException;

public class App {
    private static final int DEFAULT_PORT = 8888;

    public static void main(String[] args) {
        try {
            String port = System.getenv("PORT");
            int serverPort;

            if (port == null || port.isEmpty()) {
                serverPort = DEFAULT_PORT;
            } else {
                serverPort = Integer.parseInt(port);
            }
            Client client = new Client(serverPort);
            Runner runner = new Runner(client);
            runner.ConsoleMode();
        } catch (SocketException e) {
            System.out.println("Ошибка при обработке сетевого пакета: " + e.getMessage());
        } catch (InterruptedException e) {
            System.out.println("работа приложения прервана");
        }
    }
}
