package server.network;

import com.google.common.primitives.Bytes;
import common.requests.Request;
import common.utility.SerializationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.SocketAddress;
import java.nio.channels.DatagramChannel;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.RecursiveAction;

public class ReceiveModule extends RecursiveAction {
    private static final Logger log = LoggerFactory.getLogger(ReceiveModule.class);
    private final byte[] data;
    private final SocketAddress address;
    private final DatagramChannel datagramChannel;
    private final Map<SocketAddress, byte[]> clientData;
    private final UDPServer server;

    public ReceiveModule(byte[] data, SocketAddress address, DatagramChannel datagramChannel, Map<SocketAddress, byte[]> clientData, UDPServer server) {
        this.data = data;
        this.address = address;
        this.datagramChannel = datagramChannel;
        this.clientData = clientData;
        this.server = server;
    }

    @Override
    protected void compute() {
        byte[] combined;

        synchronized (clientData) {
            byte[] prevData = clientData.getOrDefault(address, new byte[0]);
            combined = Bytes.concat(prevData, Arrays.copyOf(data, data.length - 1));

            if (data[data.length - 1] == 1) {
                clientData.remove(address);
            } else {
                clientData.put(address, combined);
                return;
            }
        }

        try {
            Request request = (Request) SerializationUtils.deserialize(combined);
            log.info("данные получены");

            new Thread(() -> server.handleRequest(request, address, datagramChannel)).start();
        } catch (IOException | ClassNotFoundException e) {
            log.error("Ошибка десериализации, очищаю буфер для {}", address);
            clientData.remove(address);
        }
    }
}
