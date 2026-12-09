import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.util.ArrayList;

public class ClientHandler implements Runnable {
    private final Socket connection;
    private final BufferedWriter output;
    private String userName;

    public ClientHandler(Socket socket) throws IOException {
        connection = socket;

        output = new BufferedWriter(
                new OutputStreamWriter(connection.getOutputStream(), StandardCharsets.UTF_8));
    }

    public Socket getSocketClient() {
        return connection;
    }

    public String getUserName() {
        return userName;
    }

    public void handle() throws IOException {
        BufferedReader input = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));

        while (true) {
            userName = input.readLine();
            if (userName == null) {
                return;
            }

            userName = userName.trim();
            if (!userName.matches("\\S+")) {
                sendMessage("Имя должно быть одним словом без пробелов.");
                continue;
            }

            if (!ChatServer.addClient(this)) {
                sendMessage("Имя уже занято.");
                continue;
            }
            break;
        }

        System.out.println("Клиент подключился: " + userName);

        String message;

        while ((message = input.readLine()) != null) {
            String[] parts = message.split("\\s+", 3);

            if (parts[0].equals("@list")) {
                ArrayList<String> entries = ChatServer.getPhoneBook().list();

                if (entries.isEmpty()) {
                    sendMessage("Записная книжка пуста.");
                } else {
                    for (String entry : entries) {
                        sendMessage(entry);
                    }
                }

                continue;
            }

            if (parts[0].equals("@add")) {
                if (parts.length < 3 || parts[2].isBlank()) {
                    sendMessage("Формат: @add nickname phone");
                    continue;
                }

                try {
                    ChatServer.getPhoneBook().add(parts[1], parts[2]);
                } catch (IOException exception) {
                    sendMessage("Не удалось сохранить запись: " + exception.getMessage());
                    continue;
                }

                sendMessage("Телефон добавлен.");
                continue;
            }

            if (parts[0].equals("@senduser")) {
                if (parts.length < 3 || parts[2].isBlank()) {
                    sendMessage("Формат: @senduser имя текст");
                    continue;
                }

                boolean sent = ChatServer.sendToUser(
                        parts[1], "[Лично от " + userName + "] " + parts[2]);

                if (!sent) {
                    sendMessage("Пользователь не найден или отключился: " + parts[1]);
                }
            } else {
                ChatServer.broadcast(userName + ": " + message);
            }
        }
    }

    public synchronized void sendMessage(String message) throws IOException {
        output.write(message);
        output.newLine();
        output.flush();
    }

    @Override
    public void run() {
        try (connection) {
            handle();
        } catch (IOException exception) {
            System.out.println("Ошибка клиента: " + exception.getMessage());
        } finally {
            ChatServer.removeClient(this);
        }
    }

}
