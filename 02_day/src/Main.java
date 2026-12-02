import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Main {
    private static final String COLORS = "roygbv";

    static long solve(String program) {
        Map<Character, Integer> available = new HashMap<>();
        for (char c : program.toCharArray()) {
            available.merge(c, 1, Integer::sum);
        }

        long position = 0;
        long totalDistance = 0;
        int steps = program.length();

        for (int i = 0; i < steps; i++) {
            int currentColorIndex = (int)(position % 6);

            // Megkeressük, melyik elérhető szín visz legtávolabb
            char bestColor = 0;
            int bestDistance = -1;

            for (Map.Entry<Character, Integer> entry : available.entrySet()) {
                if (entry.getValue() <= 0) continue;

                char color = entry.getKey();
                int targetIndex = COLORS.indexOf(color);
                int dist = (targetIndex - currentColorIndex + 6) % 6;
                if (dist == 0) dist = 6;

                if (dist > bestDistance) {
                    bestDistance = dist;
                    bestColor = color;
                }
            }

            totalDistance += bestDistance;
            position += bestDistance;
            available.merge(bestColor, -1, Integer::sum);
        }

        return totalDistance;
    }

    public static void FileReading() throws IOException {
        String program = Files.readString(Path.of("input.txt")).trim();
        System.out.println("Total distance: " + solve(program));
    }

    public static void main(String[] args) throws IOException {
        FileReading();
    }
}