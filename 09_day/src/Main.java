import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main {

    private static final int[] DR = {-1, 0, 1, 0};
    private static final int[] DC = {0, 1, 0, -1};
    private static final String SHAPES = "|-F7LJ";
    private static final int[] COST = {2, 3, 5, 7, 11, 13};
    private static final int[] LINKS = {1 | 4, 2 | 8, 4 | 2, 4 | 8, 1 | 2, 1 | 8};

    public static void main(String[] args) throws IOException {
        List<String> grid = Files.readAllLines(Path.of("input.txt")).stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();

        int[][] options = initialOptions(grid);
        deduce(options);
        System.out.println("1. rész: " + printTime(options));

        int[][] solved = new LoopSolver(options).solve();
        System.out.println("2. rész: " + (solved == null ? "nincs megoldás" : printTime(solved)));
    }

    private static int[][] initialOptions(List<String> grid) {
        int[][] options = new int[grid.size()][grid.get(0).length()];

        for (int r = 0; r < options.length; r++) {
            for (int c = 0; c < options[r].length; c++) {
                char tile = grid.get(r).charAt(c);
                if (tile == '.') options[r][c] = 0b111111;
                else if (tile != '#') options[r][c] = 1 << SHAPES.indexOf(tile);
            }
        }
        return options;
    }

    private static void deduce(int[][] options) {
        boolean changed = true;
        while (changed) {
            changed = false;

            for (int r = 0; r < options.length; r++) {
                for (int c = 0; c < options[r].length; c++) {
                    for (int s = 0; s < SHAPES.length(); s++) {
                        if ((options[r][c] & (1 << s)) != 0 && !fits(options, r, c, s)) {
                            options[r][c] &= ~(1 << s);
                            changed = true;
                        }
                    }
                }
            }
        }
    }

    private static boolean fits(int[][] options, int r, int c, int shape) {
        for (int d = 0; d < 4; d++) {
            boolean wants = (LINKS[shape] & (1 << d)) != 0;
            int nr = r + DR[d];
            int nc = c + DC[d];

            if (nr < 0 || nr >= options.length || nc < 0 || nc >= options[nr].length
                    || options[nr][nc] == 0) {
                if (wants) return false;
                continue;
            }

            boolean found = false;
            for (int s = 0; s < SHAPES.length(); s++) {
                if ((options[nr][nc] & (1 << s)) != 0
                        && ((LINKS[s] & (1 << ((d + 2) % 4))) != 0) == wants) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }

    private static long printTime(int[][] options) {
        long total = 0;

        for (int r = 0; r < options.length; r++) {
            for (int c = 0; c < options[r].length; c++) {
                if (Integer.bitCount(options[r][c]) == 1) {
                    int shape = Integer.numberOfTrailingZeros(options[r][c]);
                    total += (long) COST[shape] * (1 + r + 1000L * c);
                }
            }
        }
        return total;
    }

    private static class LoopSolver {
        private static final int UNKNOWN = 0, ON = 1, OFF = 2;

        private final int rows, cols;
        private final int cells; 
        private final List<int[]> edges = new ArrayList<>();
        private final int[][] adj;
        private final boolean[] used;
        private final int[] state;
        private final int[] on, free;
        private final int[] end;
        private final int[] onCount = new int[1];
        private final Deque<int[]> queue = new ArrayDeque<>();
        private int[][] trailArray = new int[1024][];
        private int[] trailIndex = new int[1024], trailOld = new int[1024];
        private int trailSize = 0;

        private final int[][] start;

        LoopSolver(int[][] options) {
            start = options;
            rows = options.length;
            cols = options[0].length;
            used = new boolean[rows * cols];

            List<List<Integer>> lists = new ArrayList<>();
            int count = 0;
            for (int i = 0; i < rows * cols; i++) {
                lists.add(new ArrayList<>());
                used[i] = options[i / cols][i % cols] != 0;
                if (used[i]) count++;
            }
            cells = count;

            for (int i = 0; i < rows * cols; i++) {
                if (!used[i]) continue;
                if (i % cols + 1 < cols && used[i + 1]) addEdge(lists, i, i + 1, 1);
                if (i + cols < rows * cols && used[i + cols]) addEdge(lists, i, i + cols, 2);
            }

            adj = new int[rows * cols][];
            state = new int[edges.size()];
            on = new int[rows * cols];
            free = new int[rows * cols];
            end = new int[rows * cols];
            for (int i = 0; i < rows * cols; i++) {
                adj[i] = lists.get(i).stream().mapToInt(Integer::intValue).toArray();
                free[i] = adj[i].length;
                end[i] = i;
            }
        }

        private void addEdge(List<List<Integer>> lists, int a, int b, int dir) {
            lists.get(a).add(edges.size());
            lists.get(b).add(edges.size());
            edges.add(new int[]{a, b, dir});
        }

        int[][] solve() {
            for (int e = 0; e < edges.size(); e++) {
                int[] edge = edges.get(e);
                int mask = start[edge[0] / cols][edge[0] % cols];
                boolean may = false, must = true;
                for (int s = 0; s < SHAPES.length(); s++) {
                    if ((mask & (1 << s)) == 0) continue;
                    if ((LINKS[s] & (1 << edge[2])) != 0) may = true;
                    else must = false;
                }
                if (!may) queue.add(new int[]{e, OFF});
                else if (must) queue.add(new int[]{e, ON});
            }
            for (int i = 0; i < rows * cols; i++) {
                if (used[i] && !checkCell(i)) return null;
            }
            return propagate() && search() ? result() : null;
        }

        private boolean search() {
            if (!probe()) return false;

            int pick = -1;
            for (int e = 0; e < state.length; e++) {
                if (state[e] != UNKNOWN) continue;
                if (pick < 0) pick = e;
                if (on[edges.get(e)[0]] == 1 || on[edges.get(e)[1]] == 1) {
                    pick = e;
                    break;
                }
            }
            if (pick < 0) return onCount[0] == cells && connected();

            for (int value : new int[]{ON, OFF}) {
                int mark = trailSize;
                if (assume(pick, value) && search()) return true;
                undo(mark);
            }
            return false;
        }

        private boolean probe() {
            boolean changed = true;
            while (changed) {
                if (!connected()) return false;
                changed = false;
                for (int e = 0; e < state.length; e++) {
                    for (int value : new int[]{ON, OFF}) {
                        if (state[e] != UNKNOWN) break;
                        int mark = trailSize;
                        boolean ok = assume(e, value);
                        undo(mark);
                        if (!ok) {
                            if (!assume(e, value == ON ? OFF : ON)) return false;
                            changed = true;
                        }
                    }
                }
            }
            return true;
        }

        private boolean assume(int e, int value) {
            queue.add(new int[]{e, value});
            return propagate();
        }

        private boolean propagate() {
            while (!queue.isEmpty()) {
                int[] next = queue.poll();
                if (!set(next[0], next[1])) {
                    queue.clear();
                    return false;
                }
            }
            return true;
        }

        private boolean set(int e, int value) {
            if (state[e] != UNKNOWN) return state[e] == value;

            int a = edges.get(e)[0], b = edges.get(e)[1];
            if (value == ON && (on[a] == 2 || on[b] == 2)) return false;

            change(state, e, value);
            change(free, a, free[a] - 1);
            change(free, b, free[b] - 1);

            if (value == ON) {
                change(on, a, on[a] + 1);
                change(on, b, on[b] + 1);
                change(onCount, 0, onCount[0] + 1);

                int endA = end[a], endB = end[b];
                if (endA == b) {
                    // Bezárult egy hurok: csak akkor jó, ha minden mezőt tartalmaz
                    if (onCount[0] != cells) return false;
                } else {
                    change(end, endA, endB);
                    change(end, endB, endA);
                    if (onCount[0] < cells - 1) {
                        for (int other : adj[endA]) {
                            int[] o = edges.get(other);
                            if (state[other] == UNKNOWN && (o[0] == endB || o[1] == endB)) {
                                queue.add(new int[]{other, OFF});
                            }
                        }
                    }
                }
            }
            return checkCell(a) && checkCell(b);
        }

        private boolean checkCell(int i) {
            if (on[i] > 2 || on[i] + free[i] < 2) return false;
            if (free[i] > 0 && (on[i] == 2 || on[i] + free[i] == 2)) {
                int value = on[i] == 2 ? OFF : ON;
                for (int e : adj[i]) {
                    if (state[e] == UNKNOWN) queue.add(new int[]{e, value});
                }
            }
            return true;
        }

        private boolean connected() {
            int n = rows * cols;
            int[] order = new int[n], low = new int[n], via = new int[n], pos = new int[n], stack = new int[n];
            int root = 0;
            while (root < n && !used[root]) root++;
            if (root == n) return true;

            int time = 1, top = 0;
            stack[0] = root;
            order[root] = low[root] = time;
            via[root] = -1;

            while (top >= 0) {
                int v = stack[top];
                if (pos[v] < adj[v].length) {
                    int e = adj[v][pos[v]++];
                    if (state[e] == OFF || e == via[v]) continue;
                    int w = edges.get(e)[0] + edges.get(e)[1] - v;
                    if (order[w] == 0) {
                        order[w] = low[w] = ++time;
                        via[w] = e;
                        stack[++top] = w;
                    } else {
                        low[v] = Math.min(low[v], order[w]);
                    }
                } else if (--top >= 0) {
                    int parent = stack[top];
                    if (low[v] > order[parent]) return false;
                    low[parent] = Math.min(low[parent], low[v]);
                }
            }
            return time == cells;
        }

        private void change(int[] array, int index, int value) {
            if (trailSize == trailIndex.length) {
                trailArray = Arrays.copyOf(trailArray, trailSize * 2);
                trailIndex = Arrays.copyOf(trailIndex, trailSize * 2);
                trailOld = Arrays.copyOf(trailOld, trailSize * 2);
            }
            trailArray[trailSize] = array;
            trailIndex[trailSize] = index;
            trailOld[trailSize] = array[index];
            trailSize++;
            array[index] = value;
        }

        private void undo(int mark) {
            while (trailSize > mark) {
                trailSize--;
                trailArray[trailSize][trailIndex[trailSize]] = trailOld[trailSize];
            }
        }

        private int[][] result() {
            int[] links = new int[rows * cols];
            for (int e = 0; e < state.length; e++) {
                if (state[e] != ON) continue;
                int[] edge = edges.get(e);
                links[edge[0]] |= 1 << edge[2];
                links[edge[1]] |= 1 << ((edge[2] + 2) % 4);
            }

            int[][] shapes = new int[rows][cols];
            for (int i = 0; i < rows * cols; i++) {
                for (int s = 0; s < SHAPES.length(); s++) {
                    if (links[i] == LINKS[s]) shapes[i / cols][i % cols] = 1 << s;
                }
            }
            return shapes;
        }
    }
}