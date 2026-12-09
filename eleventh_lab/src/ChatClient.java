import java.net.InetAddress;
import java.io.IOException;
import java.net.DatagramSocket;
import java.util.Scanner;

public class ChatClient {

    public static void main(String[] args) throws IOException {

        InetAddress serverAddress = InetAddress.getByName(args[0]);
        int serverPort = Integer.parseInt(args[1]);

        Scanner scanner = new Scanner(System.in);

        try (DatagramSocket socket = new DatagramSocket();
                FileTransfer fileTransfer = new FileTransfer(socket.getLocalPort())) {
            fileTransfer.startListener();
            ChatSession session = new ChatSession(socket);
            session.startReceiver();
            String userName = "Клиент";

            while (true) {
                System.out.print("Введите сообщение (@name имя / @cat файл / @quit — выход): ");
                String message = scanner.nextLine();

                if (message.equals("@quit")) {
                    break;
                }

                if (message.startsWith("@name ")) {
                    userName = message.substring("@name ".length());
                    System.out.println("Ваше имя: " + userName);
                    continue;
                }

                if (message.startsWith("@cat ")) {
                    String fileName = message.substring("@cat ".length()).trim();
                    fileTransfer.showRemoteFile(serverAddress, serverPort, fileName);
                    continue;
                }

                session.sendMessage(userName + ": " + message, serverAddress, serverPort);
            }
        }

    }
}
