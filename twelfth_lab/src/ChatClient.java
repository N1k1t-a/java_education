import java.io.IOException;
import java.net.Socket;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ChatClient {

    public static void main(String args[]) throws IOException {
        String serverAddress = args[0];
        int serverPort = Integer.parseInt(args[1]);

        try (Socket connection = new Socket(serverAddress, serverPort)) {
            System.out.println("подключились к серверу");

            BufferedWriter output = new BufferedWriter(
                    new OutputStreamWriter(connection.getOutputStream(), StandardCharsets.UTF_8));

            Thread receiver = new Thread(() -> receiveMessages(connection));
            receiver.start();
            Scanner scanner = new Scanner(System.in);

            System.out.print("Ваше имя: ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String userName = scanner.nextLine();

            output.write(userName);
            output.newLine();
            output.flush();

            System.out.println("введите сообщение: ");
            while (scanner.hasNextLine()) {
                String message = scanner.nextLine();

                output.write(message);
                output.newLine();
                output.flush();
            }
        }

        System.out.println("адрс: " + serverAddress + "порт: " + serverPort);

    }

    public static void receiveMessages(Socket connection) {
        try {
            BufferedReader input = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));

            String message;

            while ((message = input.readLine()) != null) {
                System.out.println("Получено: " + message);
            }
        } catch (IOException exception) {
            if (!connection.isClosed()) {
                System.out.println("Ошибка приёма: " + exception.getMessage());
            }
        }
    }

}
