import java.util.*;
import java.nio.file.*;

public class Main {
    sealed interface Button permits
            AppendButton, MultiplyButton, DivideButton, ReplaceButton, OctButton, BkspButton {}

    record AppendButton(long digit) implements Button {}
    record MultiplyButton(long factor) implements Button {}
    record DivideButton(long divisor) implements Button {}
    record ReplaceButton(char from, char to) implements Button {}
    record OctButton() implements Button {}
    record BkspButton() implements Button {}

    static long apply(Button btn, long value) {
        return switch (btn) {
            case AppendButton b -> {
                if (value == 0) yield b.digit();
                else yield Long.parseLong(value + "" + b.digit());
            }
            case MultiplyButton b -> value * b.factor();
            case DivideButton b -> value / b.divisor();
            case ReplaceButton b -> {
                String s = String.valueOf(value);
                s = s.replace(b.from(), b.to());
                yield Long.parseLong(s);
            }
            case OctButton b -> {
                String oct = Long.toOctalString(value);
                yield Long.parseLong(oct);
            }
            case BkspButton b -> {
                String s = String.valueOf(value);
                if (s.length() == 1) yield 0L;
                else yield Long.parseLong(s.substring(0, s.length() - 1));
            }
        };
    }

    static Button parseButton(String token) {
        String s = token.substring(1, token.length() - 1);
        if (s.equals("oct")) return new OctButton();
        if (s.equals("bksp")) return new BkspButton();
        if (s.startsWith("*")) return new MultiplyButton(Long.parseLong(s.substring(1)));
        if (s.startsWith("/")) return new DivideButton(Long.parseLong(s.substring(1)));
        if (s.contains("->")) {
            String[] parts = s.split("->");
            return new ReplaceButton(parts[0].charAt(0), parts[1].charAt(0));
        }
        return new AppendButton(Long.parseLong(s));
    }

    static List<Button> parseButtons(String line) {
        List<Button> buttons = new ArrayList<>();
        int i = 0;
        while (i < line.length()) {
            if (line.charAt(i) == '[') {
                int end = line.indexOf(']', i);
                buttons.add(parseButton(line.substring(i, end + 1)));
                i = end + 1;
            } else {
                i++;
            }
        }
        return buttons;
    }

    public static void FirstPart(List<Button> buttons) {
        Set<Long> reachable = new HashSet<>();
        reachable.add(0L);

        Queue<long[]> queue = new LinkedList<>();
        queue.add(new long[]{0L, 3L});

        while (!queue.isEmpty()) {
            long[] cur = queue.poll();
            long val = cur[0];
            long steps = cur[1];
            if (steps == 0) continue;

            for (Button btn : buttons) {
                long next = apply(btn, val);
                reachable.add(next);
                queue.add(new long[]{next, steps - 1});
            }
        }

        long sum = reachable.stream().mapToLong(Long::longValue).sum();
        System.out.println("Part 1 - Elérhető számok összege: " + sum);
    }

    public static void SecondPart(List<Button> buttons) {
        Set<Long> reachable = new HashSet<>();
        Queue<Long> queue = new LinkedList<>();

        reachable.add(0L);
        queue.add(0L);

        while (!queue.isEmpty()) {
            long val = queue.poll();

            for (Button btn : buttons) {
                long next = apply(btn, val);
                if (next > 9999) continue;
                if (reachable.contains(next)) continue;
                reachable.add(next);
                queue.add(next);
            }
        }

        long sum = reachable.stream().mapToLong(Long::longValue).sum();
        System.out.println("Part 2 - Elérhető számok összege: " + sum);
    }

    public static void main(String[] args) throws Exception {
        String line = Files.readString(Path.of("input.txt")).trim();
        List<Button> buttons = parseButtons(line);
        FirstPart(buttons);
        SecondPart(buttons);
    }
}