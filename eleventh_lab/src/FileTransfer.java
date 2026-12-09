import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

public class FileTransfer implements AutoCloseable {
    private final ServerSocket serverSocket;

    public FileTransfer(int port) throws IOException {
        serverSocket = new ServerSocket(port);
    }

    public void startListener() {
        Thread listenerThread = new Thread(this::serveRequests);
        listenerThread.start();
    }

    private void serveRequests() {
        while (!serverSocket.isClosed()) {
            try (Socket connection = serverSocket.accept()) {
                handleRequest(connection);
            } catch (IOException exception) {
                if (!serverSocket.isClosed()) {
                    System.out.println("Ошибка TCP-сервера: " + exception.getMessage());
                }
            }
        }
    }

    private void handleRequest(Socket connection) throws IOException {
        DataInputStream input = new DataInputStream(connection.getInputStream());
        DataOutputStream output = new DataOutputStream(connection.getOutputStream());
        String fileName = input.readUTF();

        byte[] data;
        try {
            String content = Files.readString(Path.of(fileName), StandardCharsets.UTF_8);
            data = content.getBytes(StandardCharsets.UTF_8);
        } catch (IOException | InvalidPathException exception) {
            output.writeBoolean(false);
            output.writeUTF(exception.getMessage() == null ? "Не удалось прочитать файл" : exception.getMessage());
            output.flush();
            return;
        }

        output.writeBoolean(true);
        output.writeInt(data.length);
        output.write(data);
        output.flush();
    }

    public void showRemoteFile(InetAddress address, int port, String fileName) {
        if (fileName.isBlank()) {
            System.out.println("Использование: @cat filename");
            return;
        }

        try (Socket connection = new Socket(address, port)) {
            DataOutputStream output = new DataOutputStream(connection.getOutputStream());
            DataInputStream input = new DataInputStream(connection.getInputStream());

            output.writeUTF(fileName);
            output.flush();

            if (!input.readBoolean()) {
                System.out.println("Не удалось прочитать файл: " + input.readUTF());
                return;
            }

            int length = input.readInt();
            if (length < 0) {
                throw new IOException("Некорректный размер файла");
            }

            byte[] data = new byte[length];
            input.readFully(data);
            System.out.println("Содержимое файла " + fileName + ":");
            System.out.println(new String(data, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            System.out.println("Ошибка получения файла по TCP: " + exception.getMessage());
        }
    }

    @Override
    public void close() throws IOException {
        serverSocket.close();
    }
}
