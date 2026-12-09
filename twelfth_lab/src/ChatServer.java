import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class ChatServer {

    private static final ArrayList<ClientHandler> clients = new ArrayList<>();
    private static final PhoneBook phoneBook = new PhoneBook("phones.txt");

    public static void main(String[] args) throws IOException {

        int port = Integer.parseInt(args[0]);

        phoneBook.load();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("TCP-порт открыт: " + port);

            while (true) {
                Socket connection = serverSocket.accept();
                ClientHandler handler = new ClientHandler(connection);

                Thread thread = new Thread(handler);
                thread.start();
            }
        }

    }

    public static PhoneBook getPhoneBook() {
        return phoneBook;
    }

    public static void broadcast(String message) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                try {
                    client.sendMessage(message);
                } catch (IOException exception) {
                    System.out.println("Ошибка отправки клиенту: " + exception.getMessage());
                }
            }
        }
    }

    public static void removeClient(ClientHandler client) {
        synchronized (clients) {
            clients.remove(client);
        }
    }

    public static boolean addClient(ClientHandler client) throws IOException {
        synchronized (clients) {
            for (ClientHandler existing : clients) {
                if (existing.getUserName().equals(client.getUserName())) {
                    return false;
                }
            }

            client.sendMessage("Имя успешно добавлено");
            clients.add(client);
            return true;
        }
    }

    public static boolean sendToUser(String userName, String message) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client.getUserName().equals(userName)) {
                    try {
                        client.sendMessage(message);
                        return true;
                    } catch (IOException exception) {
                        return false;
                    }
                }
            }

            return false;
        }
    }
}
