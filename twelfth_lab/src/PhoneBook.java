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

    private final HashMap<String, ArrayList<String>> contacts = new HashMap<>();

    public PhoneBook(String fileName) {
        this.fileName = fileName;
    }

    private void addToMemory(String nickname, String phone) {
        ArrayList<String> phones = contacts.get(nickname);

        if (phones == null) {
            phones = new ArrayList<>();
            contacts.put(nickname, phones);
        }

        phones.add(phone);
    }

    public synchronized void load() throws IOException {
        try (Scanner scanner = new Scanner(
                new File(fileName), StandardCharsets.UTF_8)) {

            contacts.clear();

            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().trim().split("\\s+", 2);

                if (parts.length == 2) {
                    addToMemory(parts[0], parts[1]);
                }
            }
        }
    }

    public synchronized ArrayList<String> list() {
        ArrayList<String> result = new ArrayList<>();

        for (String nickname : contacts.keySet()) {
            ArrayList<String> phones = contacts.get(nickname);
            result.add(nickname + ": " + String.join(", ", phones));
        }

        return result;
    }

    public synchronized void add(String nickname, String phone) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileName, StandardCharsets.UTF_8, true))) {

            writer.newLine();
            writer.write(nickname + " " + phone);
        }

        addToMemory(nickname, phone);
    }
}