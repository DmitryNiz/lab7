package client.network;

import com.google.common.primitives.Bytes;
import common.requests.Request;
import common.responses.Response;
import common.utility.SerializationUtils;
import common.utility.User;

import java.io.IOException;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.concurrent.locks.LockSupport;

public class Client {
    private final int PACKET_SIZE = 1024;
    private final int DATA_SIZE = PACKET_SIZE - 1;

    private final DatagramSocket socket;
    private final int port;
    private User user;

    public Client(int port) throws SocketException {
        this.port = port;
        this.socket = new DatagramSocket();
        this.user = new User();
    }

    public Response sendAndReceiveData(Request request) throws IOException, ClassNotFoundException {
        sendData(request);
        return receiveData();
    }

    public void sendData(Request request) throws IOException {
        byte[] data = SerializationUtils.serialize(request);
        byte[][] ret = new byte[(int) Math.ceil(data.length / (double) DATA_SIZE)][DATA_SIZE];

        int start = 0;
        for (int i = 0; i < ret.length; i++) {
            ret[i] = Arrays.copyOfRange(data, start, start + DATA_SIZE);
            start += DATA_SIZE;
        }
        InetAddress address = InetAddress.getByName("localhost");
        for (int i = 0; i < ret.length; i++) {
            byte[] chunk = ret[i];
            if (i != ret.length - 1) {
                DatagramPacket datagramPacket = new DatagramPacket(ByteBuffer.allocate(PACKET_SIZE).put(chunk).array(), PACKET_SIZE, address, port);
                socket.send(datagramPacket);
            } else {
                chunk = Bytes.concat(chunk, new byte[]{1});
                DatagramPacket datagramPacket = new DatagramPacket(ByteBuffer.allocate(PACKET_SIZE).put(chunk).array(), PACKET_SIZE, address, port);
                socket.send(datagramPacket);
            }
            LockSupport.parkNanos(300_000);
        }
    }

    public Response receiveData() throws IOException, ClassNotFoundException {
        socket.setSoTimeout(8000);

        var received = false;
        var result = new byte[0];

        try {
            while (!received) {
                var data = new byte[PACKET_SIZE];

                var dp = new DatagramPacket(data, PACKET_SIZE);
                socket.receive(dp);
                if (data[PACKET_SIZE - 1] == 1) {
                    received = true;
                }
                result = Bytes.concat(result, Arrays.copyOf(data, data.length - 1));
            }
        } catch (SocketTimeoutException e) {
            throw new IOException("Превышено время ожидания ответа от сервера.");
        }
        return (Response) SerializationUtils.deserialize(result);
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
