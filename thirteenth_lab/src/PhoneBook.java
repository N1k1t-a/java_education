import java.util.ArrayList;
import java.util.HashMap;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.io.BufferedWriter;
import java.io.FileWriter;

public class PhoneBook {
    private final String fileName;

    private final HashMap<String, ArrayList<String>> contacts = new HashMap<String, ArrayList<String>>();

    public PhoneBook(String fileName) {
        this.fileName = fileName;
    }

    private void addMemory(String nickname, String phone) {
        ArrayList<String> phones = contacts.get(nickname);

        if (phones == null) {
            phones = new ArrayList<>();
            contacts.put(nickname, phones);
        }

        phones.add(phone);
    }

    private void addMemoryUser(String nickname) {
        if (!contacts.containsKey(nickname)) {
            contacts.put(nickname, new ArrayList<>());
        }

    }

    public synchronized void load() throws IOException {
        try (Scanner scanner = new Scanner(
                new File(fileName), StandardCharsets.UTF_8)) {
            contacts.clear();

            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().trim().split("\\s+", 2);

                if (parts.length == 2) {
                    addMemory(parts[0], parts[1]);
                } else if (parts.length == 1 && !parts[0].isEmpty()) {
                    addMemoryUser(parts[0]);
                }

            }
        }
    }

    public synchronized ArrayList<String> list() {
        ArrayList<String> allBook = new ArrayList<>();

        for (String nickname : contacts.keySet()) {
            ArrayList<String> phonesNumbers = new ArrayList<>();
            phonesNumbers = contacts.get(nickname);
            String oneString = new String(nickname + ": " + String.join(", ", phonesNumbers));
            allBook.add(oneString);
        }

        return allBook;
    }

    public synchronized boolean add(String nickname, String phone) throws IOException {
        ArrayList<String> phones = contacts.get(nickname);
        if (phones == null) {
            return false;
        }

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileName, StandardCharsets.UTF_8, true))) {
            writer.newLine();
            writer.write(nickname + " " + phone);
        }

        phones.add(phone);
        return true;
    }

    public synchronized void addUser(String nickname) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileName, StandardCharsets.UTF_8, true))) {
            writer.newLine();
            writer.write(nickname);

        }
        addMemoryUser(nickname);
    }

    public synchronized String find(String nickname) {
        ArrayList<String> phones = contacts.get(nickname);

        if (phones == null) {
            return null;
        }

        String oneString = new String(nickname + ": " + String.join(", ", phones));

        return oneString;

    }
}
