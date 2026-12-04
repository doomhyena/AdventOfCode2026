import java.util.*;
import java.nio.file.*;

public class Main {

    static int minInstructions(String barcode) {
        int n = barcode.length();

        for (int k = 1; k <= n; k++) {
            if (isCompatible(barcode, k)) return k;
        }

        return n;
    }

    static boolean isCompatible(String barcode, int k) {
        char[] pattern = new char[k];

        for (int i = 0; i < barcode.length(); i++) {
            char c = barcode.charAt(i);
            int pos = i % k;

            if (c == '?') continue;

            if (pattern[pos] == 0) {
                pattern[pos] = c;
            } else if (pattern[pos] != c) {
                return false;
            }
        }
        return true;
    }

    public static void FirstPart() throws Exception {
        List<String> lines = Files.readAllLines(Path.of("input.txt"));

        long total = 0;
        for (String line : lines) {
            if (!line.isEmpty()) {
                total += minInstructions(line);
            }
        }

        System.out.println("Part 1 - Összes instrukció: " + total);
    }

    public static void SecondPart() throws Exception {
        List<String> lines = Files.readAllLines(Path.of("input.txt"));

        String barcode = String.join("", lines);

        System.out.println("Part 2 - Összes instrukció: " + minInstructions(barcode));
    }

    public static void main(String[] args) throws Exception {
        FirstPart();
        SecondPart();
    }
}