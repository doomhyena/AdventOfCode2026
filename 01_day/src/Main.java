import java.nio.file.*;
import java.util.*;
import java.io.IOException;

public class Main {
    public static void mostcommon() throws IOException {
        List<String> lines = Files.readAllLines(Path.of("input.txt"));

        Map<Integer, Integer> frequency = new HashMap<>();

        for (String line : lines) {
            if (line.isBlank()) continue;

            int id = Integer.parseInt(line.trim());

            frequency.put(id, frequency.getOrDefault(id, 0) + 1);
        }

        List<Map.Entry<Integer, Integer>> sorted =
                new ArrayList<>(frequency.entrySet());

        sorted.sort((a, b) ->
                Integer.compare(b.getValue(), a.getValue())
        );

        long result = 1;

        for (int i = 0; i < 3; i++) {
            int id = sorted.get(i).getKey();
            int count = sorted.get(i).getValue();

            System.out.println("ID: " + id + ", előfordulás: " + count);

            result *= id;
        }

        System.out.println("Eredmény: " + result);
    }
    public static void leastcommon() throws IOException {

        List<String> lines = Files.readAllLines(Path.of("input.txt"));

        Map<Integer, Integer> frequency = new HashMap<>();

        for (String line : lines) {
            if (line.isBlank()) continue;

            int id = Integer.parseInt(line.trim());

            frequency.put(id, frequency.getOrDefault(id, 0) + 1);
        }

        List<Map.Entry<Integer, Integer>> sorted =
                new ArrayList<>(frequency.entrySet());

        sorted.sort((a, b) ->
                Integer.compare(a.getValue(), b.getValue())
        );

        long result = 1;

        for (int i = 0; i < 3; i++) {
            int id = sorted.get(i).getKey();
            int count = sorted.get(i).getValue();

            System.out.println("ID: " + id + ", előfordulás: " + count);

            result *= id;
        }

        System.out.println("Eredmény: " + result);
    }
    public static void main(String[] args) throws IOException {
        mostcommon();
        leastcommon();
    }
}
