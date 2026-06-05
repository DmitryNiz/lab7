package server.network;

import com.google.common.primitives.Bytes;
import common.requests.Request;
import common.responses.Response;
import common.utility.SerializationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import server.utility.CommandManager;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;


public class UDPServer {

    private static final Logger log = LoggerFactory.getLogger(UDPServer.class);
    private final int PACKET_SIZE = 1024;
    private final int DATA_SIZE = PACKET_SIZE - 1;
    private final CommandManager commandManager;
    private final Map<SocketAddress, byte[]> clientData = Collections.synchronizedMap(new HashMap<>());
    private final InetSocketAddress address;

    private final ForkJoinPool forkJoinPool = new ForkJoinPool();
    private final ExecutorService responsePool = Executors.newCachedThreadPool();

    public UDPServer(CommandManager commandManager, int port) {
        this.commandManager = commandManager;
        this.address = new InetSocketAddress("0.0.0.0", port);
    }


    public void run() throws IOException {
        try (Selector selector = Selector.open();
             DatagramChannel server = DatagramChannel.open()) {
            server.configureBlocking(false);
            server.bind(this.address);
            server.register(selector, SelectionKey.OP_READ);
            log.info("Сервер запущен на порту {}", this.address.getPort());

            ByteBuffer buffer = ByteBuffer.allocate(PACKET_SIZE);

            while (true) {
                if (selector.select() == 0) continue;

                Iterator<SelectionKey> keys = selector.selectedKeys().iterator();
                while (keys.hasNext()) {
                    SelectionKey key = keys.next();
                    keys.remove();

                    if (key.isReadable()) {
                        DatagramChannel clientChannel = (DatagramChannel) key.channel();
                        buffer.clear();

                        SocketAddress clientAddress = clientChannel.receive(buffer);

                        if (clientAddress == null) continue;

                        buffer.flip();

                        byte[] data = new byte[buffer.remaining()];
                        buffer.get(data);
                        synchronized (address.toString().intern()) {
                            forkJoinPool.submit(new ReceiveModule(data, clientAddress, clientChannel, clientData, this));
                        }
                    }
                }
            }
        }
    }

    protected void handleRequest(Request clientRequest, SocketAddress socketAddress, DatagramChannel datagramChannel) {
        log.info("началось исполнение");
        Response response = commandManager.detectCommand(clientRequest, clientRequest.getUser());
        log.info("исполнение успешно");
        responsePool.submit(() -> sendData(response, socketAddress, datagramChannel));
    }


    private void sendData(Response response, SocketAddress socketAddress, DatagramChannel datagramChannel) {
        try {
            byte[] data = SerializationUtils.serialize(response);

            byte[][] ret = new byte[(int) Math.ceil(data.length / (double) DATA_SIZE)][DATA_SIZE];

            int start = 0;
            for (int i = 0; i < ret.length; i++) {
                ret[i] = Arrays.copyOfRange(data, start, start + DATA_SIZE);
                start += DATA_SIZE;
            }

            for (int i = 0; i < ret.length; i++) {
                var chunk = ret[i];
                if (i == ret.length - 1) {
                    var lastChunk = Bytes.concat(chunk, new byte[]{1});
                    datagramChannel.send(ByteBuffer.wrap(lastChunk), socketAddress);
                } else {
                    var answer = Bytes.concat(chunk, new byte[]{0});
                    datagramChannel.send(ByteBuffer.wrap(answer), socketAddress);
                }
            }
            log.info("Ответ отправлен на {}", socketAddress);
        } catch (IOException e) {
            log.error("Не удалось сериализовать объект");
        }
    }
}
