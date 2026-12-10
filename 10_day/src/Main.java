import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main {

    public static void main(String[] args) throws IOException {
        String input = Files.readString(Path.of("input.txt")).replace("\r", "").strip();

        BigInteger part1 = BigInteger.ONE;
        BigInteger part2 = BigInteger.ONE;

        for (String block : input.split("\n\\s*\n")) {
            String[] grid = block.split("\n");
            part1 = part1.multiply(BigInteger.valueOf(solveRegion(grid)));
            part2 = part2.multiply(BigInteger.valueOf(broadcast(grid)));
        }
        System.out.println("1. rész: " + part1);
        System.out.println("2. rész: " + part2);
    }

    private static long solveRegion(String[] grid) {
        List<int[]> robots = new ArrayList<>();
        List<int[]> shelters = new ArrayList<>();

        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length(); c++) {
                if (grid[r].charAt(c) == '@') robots.add(new int[]{r, c});
                if (grid[r].charAt(c) == 'S') shelters.add(new int[]{r, c});
            }
        }

        long[][] cost = new long[robots.size()][shelters.size()];
        for (int i = 0; i < robots.size(); i++) {
            int[][] dist = bfs(grid, robots.get(i));
            for (int j = 0; j < shelters.size(); j++) {
                int d = dist[shelters.get(j)[0]][shelters.get(j)[1]];
                cost[i][j] = d < 0 ? 1_000_000_000L : d; // elérhetetlen
            }
        }
        return assign(cost);
    }

    private static int[][] bfs(String[] grid, int[] start) {
        int[][] dist = new int[grid.length][grid[0].length()];
        for (int[] row : dist) Arrays.fill(row, -1);

        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(start);
        dist[start[0]][start[1]] = 0;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            for (int[] d : dirs) {
                int r = p[0] + d[0];
                int c = p[1] + d[1];
                if (r < 0 || r >= grid.length || c < 0 || c >= grid[r].length()
                        || grid[r].charAt(c) == '#' || dist[r][c] >= 0) continue;

                dist[r][c] = dist[p[0]][p[1]] + 1;
                queue.add(new int[]{r, c});
            }
        }
        return dist;
    }

    private static long assign(long[][] cost) {
        int n = cost.length;
        int m = cost[0].length;
        long[] u = new long[n + 1], v = new long[m + 1];
        int[] owner = new int[m + 1], way = new int[m + 1];

        for (int i = 1; i <= n; i++) {
            owner[0] = i;
            int j0 = 0;
            long[] min = new long[m + 1];
            Arrays.fill(min, Long.MAX_VALUE);
            boolean[] visited = new boolean[m + 1];

            do {
                visited[j0] = true;
                int i0 = owner[j0], j1 = 0;
                long delta = Long.MAX_VALUE;

                for (int j = 1; j <= m; j++) {
                    if (visited[j]) continue;
                    long current = cost[i0 - 1][j - 1] - u[i0] - v[j];
                    if (current < min[j]) {
                        min[j] = current;
                        way[j] = j0;
                    }
                    if (min[j] < delta) {
                        delta = min[j];
                        j1 = j;
                    }
                }
                for (int j = 0; j <= m; j++) {
                    if (visited[j]) {
                        u[owner[j]] += delta;
                        v[j] -= delta;
                    } else {
                        min[j] -= delta;
                    }
                }
                j0 = j1;
            } while (owner[j0] != 0);

            do {
                owner[j0] = owner[way[j0]];
                j0 = way[j0];
            } while (j0 != 0);
        }

        long total = 0;
        for (int j = 1; j <= m; j++) {
            if (owner[j] != 0) total += cost[owner[j] - 1][j - 1];
        }
        return total;
    }
    
    private static class Cell {
        int[][] next;
        int[][][] prev; 
        int start, shelter;
        int size() { return next.length; }
    }

    private static final int DENSE_LIMIT = 50_000_000;

    private static int broadcast(String[] grid) {
        List<Cell> parts = compartments(grid);

        long states = 1;
        for (Cell c : parts) {
            states *= c.size();
            if (states > DENSE_LIMIT) return guidedSearch(parts);
        }
        int[] all = new int[parts.size()];
        for (int i = 0; i < all.length; i++) all[i] = i;
        Table table = new Table(parts, all);
        int result = table.distance[table.index(parts.stream().mapToInt(c -> c.start).toArray())];
        if (result < 0) throw new IllegalStateException("A régió nem oldható meg");
        return result;
    }

    private static List<Cell> compartments(String[] grid) {
        List<Cell> result = new ArrayList<>();
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length(); c++) {
                if (grid[r].charAt(c) != '@') continue;

                int[][] dist = bfs(grid, new int[]{r, c});
                List<int[]> cells = new ArrayList<>();
                Map<Integer, Integer> id = new HashMap<>();
                for (int y = 0; y < grid.length; y++) {
                    for (int x = 0; x < grid[y].length(); x++) {
                        if (dist[y][x] < 0) continue;
                        id.put(y * 100_000 + x, cells.size());
                        cells.add(new int[]{y, x});
                    }
                }

                Cell part = new Cell();
                part.next = new int[cells.size()][4];
                part.prev = new int[4][cells.size()][];
                int robots = 0, shelters = 0;

                for (int i = 0; i < cells.size(); i++) {
                    int y = cells.get(i)[0], x = cells.get(i)[1];
                    if (grid[y].charAt(x) == '@') { robots++; part.start = i; }
                    if (grid[y].charAt(x) == 'S') { shelters++; part.shelter = i; }
                    for (int d = 0; d < 4; d++) {
                        part.next[i][d] = id.getOrDefault((y + dirs[d][0]) * 100_000 + x + dirs[d][1], i);
                    }
                }
                if (robots != 1 || shelters != 1) {
                    throw new IllegalStateException("Egy részben pontosan 1 robot és 1 menedék kell");
                }

                for (int d = 0; d < 4; d++) {
                    List<List<Integer>> from = new ArrayList<>();
                    for (int i = 0; i < cells.size(); i++) from.add(new ArrayList<>());
                    for (int i = 0; i < cells.size(); i++) from.get(part.next[i][d]).add(i);
                    for (int i = 0; i < cells.size(); i++) {
                        part.prev[d][i] = from.get(i).stream().mapToInt(Integer::intValue).toArray();
                    }
                }
                result.add(part);
            }
        }
        return result;
    }

    private static class Table {
        final int[] robots;
        final int[] weight;
        final short[] distance;

        Table(List<Cell> parts, int[] robots) {
            this.robots = robots;
            int k = robots.length;
            weight = new int[k];
            int total = 1;
            for (int i = 0; i < k; i++) {
                weight[i] = total;
                total *= parts.get(robots[i]).size();
            }

            distance = new short[total];
            Arrays.fill(distance, (short) -1);
            int[] queue = new int[total];
            int head = 0, tail = 0;

            int goal = 0;
            for (int i = 0; i < k; i++) goal += parts.get(robots[i]).shelter * weight[i];
            distance[goal] = 0;
            queue[tail++] = goal;

            int[] pos = new int[k];
            int[][] options = new int[k][];
            int[] choice = new int[k];

            while (head < tail) {
                int state = queue[head++];
                for (int i = 0, rest = state; i < k; i++) {
                    int size = parts.get(robots[i]).size();
                    pos[i] = rest % size;
                    rest /= size;
                }

                directions:
                for (int d = 0; d < 4; d++) {
                    for (int i = 0; i < k; i++) {
                        options[i] = parts.get(robots[i]).prev[d][pos[i]];
                        if (options[i].length == 0) continue directions;
                        choice[i] = 0;
                    }
                    // Az előző állapotok: a robotok lehetséges előző helyeinek minden kombinációja
                    while (true) {
                        int before = 0;
                        for (int i = 0; i < k; i++) before += options[i][choice[i]] * weight[i];
                        if (distance[before] < 0) {
                            distance[before] = (short) (distance[state] + 1);
                            queue[tail++] = before;
                        }
                        int i = 0;
                        while (i < k && ++choice[i] == options[i].length) choice[i++] = 0;
                        if (i == k) break;
                    }
                }
            }
        }

        int index(int[] positions) {
            int index = 0;
            for (int i = 0; i < robots.length; i++) index += positions[robots[i]] * weight[i];
            return index;
        }
    }

    private static int guidedSearch(List<Cell> parts) {
        int k = parts.size();
        int bits = 1;
        for (Cell c : parts) {
            while ((1 << bits) < c.size()) bits++;
        }
        if (k * bits > 63) throw new IllegalStateException("Túl nagy régió");

        List<Table> tables = new ArrayList<>();
        int group = Math.min(4, k);
        int[] pick = new int[group];
        for (int i = 0; i < group; i++) pick[i] = i;
        while (true) {
            tables.add(new Table(parts, pick.clone()));
            int i = group - 1;
            while (i >= 0 && pick[i] == k - group + i) i--;
            if (i < 0) break;
            pick[i]++;
            for (int j = i + 1; j < group; j++) pick[j] = pick[j - 1] + 1;
        }

        int[] pos = new int[k];
        long goal = 0;
        for (int i = 0; i < k; i++) {
            pos[i] = parts.get(i).start;
            goal |= (long) parts.get(i).shelter << (i * bits);
        }

        LongMap best = new LongMap();
        List<LongStack> buckets = new ArrayList<>();
        long start = pack(pos, bits);
        int h = estimate(tables, pos, 0);
        best.improve(start, 0);
        push(buckets, h, start);

        int[] moved = new int[k];
        long mask = (1L << bits) - 1;

        for (int f = h; f < buckets.size(); f++) {
            LongStack bucket = buckets.get(f);
            if (bucket == null) continue;

            while (bucket.size > 0) {
                long key = bucket.pop();
                for (int i = 0; i < k; i++) pos[i] = (int) ((key >>> (i * bits)) & mask);
                int steps = best.get(key);
                if (key == goal) return steps;

                for (int d = 0; d < 4; d++) {
                    for (int i = 0; i < k; i++) moved[i] = parts.get(i).next[pos[i]][d];
                    long newKey = pack(moved, bits);
                    if (newKey == key || !best.improve(newKey, steps + 1)) continue;
                    int estimate = estimate(tables, moved, 0);
                    if (estimate >= 0) push(buckets, Math.max(f, steps + 1 + estimate), newKey);
                }
            }
            buckets.set(f, null);
        }
        throw new IllegalStateException("A régió nem oldható meg");
    }

    private static int estimate(List<Table> tables, int[] pos, int max) {
        for (Table t : tables) {
            int d = t.distance[t.index(pos)];
            if (d < 0) return -1;
            if (d > max) max = d;
        }
        return max;
    }

    private static long pack(int[] positions, int bits) {
        long key = 0;
        for (int i = 0; i < positions.length; i++) key |= (long) positions[i] << (i * bits);
        return key;
    }

    private static void push(List<LongStack> buckets, int f, long key) {
        while (buckets.size() <= f) buckets.add(null);
        if (buckets.get(f) == null) buckets.set(f, new LongStack());
        buckets.get(f).push(key);
    }

    private static class LongStack {
        long[] data = new long[1024];
        int size;
        void push(long v) {
            if (size == data.length) data = Arrays.copyOf(data, size + size / 2);
            data[size++] = v;
        }
        long pop() { return data[--size]; }
    }

    private static class LongMap {
        long[] keys = new long[1 << 16];
        short[] values = new short[1 << 16];
        int size;

        private int slot(long key) {
            int mask = keys.length - 1;
            int i = (int) ((key * 0x9E3779B97F4A7C15L) >>> 32) & mask;
            while (values[i] != 0 && keys[i] != key) i = (i + 1) & mask;
            return i;
        }

        int get(long key) { return values[slot(key)] - 1; }

        boolean improve(long key, int steps) {
            int i = slot(key);
            if (values[i] != 0 && values[i] <= steps + 1) return false;
            if (values[i] == 0) size++;
            keys[i] = key;
            values[i] = (short) (steps + 1);
            if (size > keys.length * 0.7) grow();
            return true;
        }

        private void grow() {
            long[] oldKeys = keys;
            short[] oldValues = values;
            keys = new long[oldKeys.length * 2];
            values = new short[oldValues.length * 2];
            for (int i = 0; i < oldKeys.length; i++) {
                if (oldValues[i] == 0) continue;
                int j = slot(oldKeys[i]);
                keys[j] = oldKeys[i];
                values[j] = oldValues[i];
            }
        }
    }
}