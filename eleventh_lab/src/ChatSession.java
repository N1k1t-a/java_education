import java.io.IOException;
import java.net.DatagramPacket;
import java.nio.charset.StandardCharsets;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;

public class ChatSession {

    private DatagramSocket socket;
    private volatile InetSocketAddress peerAddress;

    public ChatSession(DatagramSocket socket) {
        this.socket = socket;
    }

    public void startReceiver() {
        Thread receiverThread = new Thread(() -> receiveMessages());
        receiverThread.start();
    }

    public InetSocketAddress getPeerAddress() {
        return peerAddress;
    }

    public void receiveMessages() {
        while (true) {
            byte[] buffer = new byte[1024];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            try {
                socket.receive(packet);

                if (peerAddress == null) {
                    peerAddress = new InetSocketAddress(packet.getAddress(), packet.getPort());
                }

                String message = new String(
                        packet.getData(),
                        0,
                        packet.getLength(),
                        StandardCharsets.UTF_8);

                System.out.println("Получено сообщение " + message);

            } catch (IOException exception) {
                System.out.println("Прием завершился: " + exception.getMessage());
                return;
            }
        }
    }

    public void sendMessage(String message, InetAddress address, int port) throws IOException {
        byte[] data = message.getBytes(StandardCharsets.UTF_8);
        DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
        socket.send(packet);
    }

}
