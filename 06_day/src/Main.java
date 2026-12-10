import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main {

    record Point(int x, int y) {
        Point plus(Point o)  { return new Point(x + o.x, y + o.y); }
        Point minus(Point o) { return new Point(x - o.x, y - o.y); }
    }

    public static void main(String[] args) throws IOException {
        Map<String, Set<String>> graph = readGraph(Path.of("input.txt"));
        int n = (int) Math.round(Math.sqrt(graph.size()));

        List<String> corners = graph.keySet().stream()
                .filter(id -> graph.get(id).size() == 2)
                .toList();

        System.out.println("1. rész: " + part1(graph, corners, n));
        System.out.println("2. rész: " + part2(graph, corners, n));
    }

    private static Map<String, Set<String>> readGraph(Path path) throws IOException {
        Map<String, Set<String>> graph = new HashMap<>();

        for (String line : Files.readAllLines(path)) {
            if (line.isBlank()) continue;

            String[] parts = line.trim().split("-");
            for (String to : parts[1].split(",")) {
                graph.computeIfAbsent(parts[0], k -> new HashSet<>()).add(to);
                graph.computeIfAbsent(to, k -> new HashSet<>()).add(parts[0]);
            }
        }
        return graph;
    }
    
    private static String part1(Map<String, Set<String>> graph, List<String> corners, int n) {
        List<Map<String, Integer>> distances = corners.stream()
                .map(corner -> bfs(graph, corner))
                .toList();

        return graph.keySet().stream()
                .filter(id -> distances.stream().allMatch(d -> d.get(id) == n - 1))
                .findFirst()
                .orElseThrow();
    }

    private static String part2(Map<String, Set<String>> graph, List<String> corners, int n) {
        String c0 = corners.get(0);
        Map<String, Integer> d0 = bfs(graph, c0);
        String c1 = corners.stream()
                .filter(c -> d0.get(c) == n - 1)
                .findFirst()
                .orElseThrow();
        Map<String, Integer> d1 = bfs(graph, c1);

        Map<String, Point> local = new HashMap<>();
        for (String id : graph.keySet()) {
            int a = d0.get(id);
            int b = d1.get(id);
            local.put(id, new Point((a - b + n - 1) / 2, (a + b - (n - 1)) / 2));
        }

        for (boolean swap : new boolean[]{false, true}) {
            for (int sx : new int[]{1, -1}) {
                for (int sy : new int[]{1, -1}) {
                    Point offset = new Point(47, 30)
                            .minus(transform(local.get("1"), swap, sx, sy));

                    Point p2 = transform(local.get("2"), swap, sx, sy).plus(offset);
                    Point p3 = transform(local.get("3"), swap, sx, sy).plus(offset);

                    if (p2.equals(new Point(29, 59)) && p3.equals(new Point(56, 35))) {
                        Point result = transform(local.get("2026"), swap, sx, sy).plus(offset);
                        return result.x() + "," + result.y();
                    }
                }
            }
        }
        throw new IllegalStateException("Egyik tájolás sem illeszkedik");
    }

    private static Point transform(Point p, boolean swap, int sx, int sy) {
        int x = swap ? p.y() : p.x();
        int y = swap ? p.x() : p.y();
        return new Point(sx * x, sy * y);
    }

    private static Map<String, Integer> bfs(Map<String, Set<String>> graph, String start) {
        Map<String, Integer> dist = new HashMap<>();
        Deque<String> queue = new ArrayDeque<>();

        dist.put(start, 0);
        queue.add(start);

        while (!queue.isEmpty()) {
            String current = queue.poll();

            for (String next : graph.get(current)) {
                if (!dist.containsKey(next)) {
                    dist.put(next, dist.get(current) + 1);
                    queue.add(next);
                }
            }
        }
        return dist;
    }
}