import java.util.*;
import java.nio.file.*;

public class Main {
    static List<String> lines;
    static int rows, cols;
    static Set<Long> trees = new HashSet<>();

    public static void FileReading() throws Exception {
        lines = Files.readAllLines(Path.of("input.txt"));
        rows = lines.size();
        cols = lines.isEmpty() ? 0 : lines.get(0).length();
    }

    public static void PartOne() throws Exception {
        FileReading();

        List<List<Integer>> treeColumns = new ArrayList<>();
        for (String line : lines) {
            List<Integer> cols_in_row = new ArrayList<>();
            for (int c = 0; c < line.length(); c++) {
                if (line.charAt(c) == '#') cols_in_row.add(c);
            }
            treeColumns.add(cols_in_row);
        }

        Map<Long, List<Integer>> pairRows = new HashMap<>();
        long count = 0;

        for (int r = 0; r < rows; r++) {
            List<Integer> treesInRow = treeColumns.get(r);
            int n = treesInRow.size();

            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    int c1 = treesInRow.get(i);
                    int c2 = treesInRow.get(j);
                    int side = c2 - c1;

                    long key = (long) c1 * 100000 + c2;
                    List<Integer> prevRows = pairRows.getOrDefault(key, new ArrayList<>());

                    for (int prevR : prevRows) {
                        if (r - prevR == side) {
                            count++;
                        }
                    }

                    prevRows.add(r);
                    pairRows.put(key, prevRows);
                }
            }
        }

        System.out.println("Part 1 - Négyzetek száma: " + count);
    }

    static long encode(int r, int c) {
        return (long) r * 100000 + c;
    }

    static boolean hasTree(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) return false;
        return trees.contains(encode(r, c));
    }

    static boolean isSmallest(int r1, int c1, int r2, int c2, int r3, int c3, int r4, int c4) {
        return strictlyLess(r1, c1, r2, c2)
                && strictlyLess(r1, c1, r3, c3)
                && strictlyLess(r1, c1, r4, c4);
    }

    static boolean strictlyLess(int r1, int c1, int r2, int c2) {
        return r1 < r2 || (r1 == r2 && c1 < c2);
    }

    public static void PartTwo() throws Exception {
        trees.clear();
        FileReading();

        List<int[]> treeList = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            String line = lines.get(r);
            for (int c = 0; c < line.length(); c++) {
                if (line.charAt(c) == '#') {
                    trees.add(encode(r, c));
                    treeList.add(new int[]{r, c});
                }
            }
        }

        long count = 0;
        int n = treeList.size();

        for (int i = 0; i < n; i++) {
            int r1 = treeList.get(i)[0];
            int c1 = treeList.get(i)[1];

            for (int j = i + 1; j < n; j++) {
                int r2 = treeList.get(j)[0];
                int c2 = treeList.get(j)[1];

                int dr = r2 - r1;
                int dc = c2 - c1;

                int r3 = r1 + dc;
                int c3 = c1 - dr;
                int r4 = r2 + dc;
                int c4 = c2 - dr;

                if (!hasTree(r3, c3) || !hasTree(r4, c4)) continue;
                if (isSmallest(r1, c1, r2, c2, r3, c3, r4, c4)) {
                    count++;
                }
            }
        }

        System.out.println("Part 2 - Négyzetek száma: " + count);
    }

    public static void main(String[] args) throws Exception {
        PartOne();
        PartTwo();
    }
}