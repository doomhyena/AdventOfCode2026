import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main {

    public static void main(String[] args) throws IOException {
        Map<String, String> params = new HashMap<>();
        for (String line : Files.readAllLines(Path.of("input.txt"))) {
            if (line.isBlank()) continue;
            String[] parts = line.split(":", 2);
            params.put(parts[0].trim(), parts[1].trim());
        }

        String seed = params.get("Seed");
        long start = Long.parseLong(params.get("Password start"));
        int length = Integer.parseInt(params.get("Password length"));

        System.out.println("1. rész: " + password(seed, start, length));
        System.out.println("2. rész: " + password(seed, start + 100_000_000_000_000L, length));
    }

    private static String password(String seed, long start, int length) {
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < length; i++) {
            password.append(letterAt(seed, start - 1 + i));
        }
        return password.toString();
    }

    private static char letterAt(String seed, long pos) {
        long step = 0;
        long len = seed.length();

        while (len <= pos) {
            step++;
            len += step;
        }

        while (pos >= seed.length()) {
            while (len - step > pos) {
                len -= step;
                step--;
            }
            long offset = pos - (len - step);
            pos = 2 * step - 2 - offset;
        }
        return seed.charAt((int) pos);
    }
}