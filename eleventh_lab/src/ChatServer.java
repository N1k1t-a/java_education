import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.util.Scanner;

public class ChatServer {
    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(args[0]);

        try (DatagramSocket socket = new DatagramSocket(port);
                FileTransfer fileTransfer = new FileTransfer(port)) {
            fileTransfer.startListener();

            ChatSession session = new ChatSession(socket);
            session.startReceiver();

            Scanner scanner = new Scanner(System.in);
            String userName = "Сервер";
            System.out.println("Сервер слушает порт " + port);

            while (true) {
                System.out.print("Введите сообщение (@name имя / @cat файл / @quit — выход): ");
                String serverMessage = scanner.nextLine();

                if (serverMessage.equals("@quit")) {
                    break;
                }

                if (serverMessage.startsWith("@name ")) {
                    userName = serverMessage.substring("@name ".length());
                    System.out.println("Ваше имя: " + userName);
                    continue;
                }

                InetSocketAddress userAddress = session.getPeerAddress();
                if (userAddress == null) {
                    System.out.println("Сначала дождитесь первого сообщения клиента.");
                    continue;
                }

                if (serverMessage.startsWith("@cat ")) {
                    String fileName = serverMessage.substring("@cat ".length()).trim();
                    fileTransfer.showRemoteFile(userAddress.getAddress(), userAddress.getPort(), fileName);
                    continue;
                }

                session.sendMessage(userName + ": " + serverMessage,
                        userAddress.getAddress(), userAddress.getPort());
            }
        }
    }
}
