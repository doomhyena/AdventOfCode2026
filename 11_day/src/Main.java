import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    private static final Pattern INSTRUCTION = Pattern.compile(
            "acc = (?:acc \\+ (-?\\d+)|(-?\\d+) - acc)(?: if acc ([<>]) (-?\\d+))?");

    public static void main(String[] args) throws IOException {
        List<String> instructions = Files.readAllLines(Path.of("input.txt"));
        long result = execute(instructions, 2026);
        System.out.println("1.feladat megoldása: " + result);
        System.out.println("2.feladat megoldása: " + countLocations(instructions, BigInteger.valueOf(2026)));
    }

    private record Interval(BigInteger min, BigInteger max) {}

    static BigInteger countLocations(List<String> instructions, BigInteger item) {
        List<Interval> intervals = List.of(new Interval(item, item));
        for (int i = instructions.size() - 1; i >= 0; i--) {
            String line = instructions.get(i);
            if (line.isBlank()) {
                continue;
            }
            Matcher matcher = INSTRUCTION.matcher(line.trim());
            if (!matcher.matches()) {
                throw new IllegalArgumentException("Érvénytelen utasítás: " + line);
            }
            boolean addition = matcher.group(1) != null;
            BigInteger operand = new BigInteger(matcher.group(addition ? 1 : 2));
            String condition = matcher.group(3);
            BigInteger limit = condition == null ? null : new BigInteger(matcher.group(4));
            List<Interval> previous = new ArrayList<>();
            for (Interval interval : intervals) {
                BigInteger min = addition ? interval.min.subtract(operand) : operand.subtract(interval.max);
                BigInteger max = addition ? interval.max.subtract(operand) : operand.subtract(interval.min);
                if (condition == null) {
                    previous.add(new Interval(min, max));
                } else if (condition.equals("<")) {
                    addInterval(previous, min, max.min(limit.subtract(BigInteger.ONE)));
                    addInterval(previous, interval.min.max(limit), interval.max);
                } else {
                    addInterval(previous, min.max(limit.add(BigInteger.ONE)), max);
                    addInterval(previous, interval.min, interval.max.min(limit));
                }
            }
            previous.sort(Comparator.comparing(Interval::min));
            intervals = new ArrayList<>();
            for (Interval interval : previous) {
                int last = intervals.size() - 1;
                if (last >= 0 && interval.min.compareTo(intervals.get(last).max.add(BigInteger.ONE)) <= 0) {
                    Interval merged = intervals.get(last);
                    intervals.set(last, new Interval(merged.min, merged.max.max(interval.max)));
                } else {
                    intervals.add(interval);
                }
            }
        }
        BigInteger count = BigInteger.ZERO;
        for (Interval interval : intervals) {
            count = count.add(interval.max.subtract(interval.min).add(BigInteger.ONE));
        }
        return count;
    }

    private static void addInterval(List<Interval> intervals, BigInteger min, BigInteger max) {
        if (min.compareTo(max) <= 0) {
            intervals.add(new Interval(min, max));
        }
    }

    static long execute(List<String> instructions, long accumulator) {
        for (String line : instructions) {
            if (line.isBlank()) {
                continue;
            }
            Matcher matcher = INSTRUCTION.matcher(line.trim());
            if (!matcher.matches()) {
                throw new IllegalArgumentException("Érvénytelen utasítás: " + line);
            }
            if (matcher.group(3) != null) {
                long limit = Long.parseLong(matcher.group(4));
                if (matcher.group(3).equals("<") ? accumulator >= limit : accumulator <= limit) {
                    continue;
                }
            }
            if (matcher.group(1) != null) {
                accumulator += Long.parseLong(matcher.group(1));
            } else {
                accumulator = Long.parseLong(matcher.group(2)) - accumulator;
            }
        }
        return accumulator;
    }
}