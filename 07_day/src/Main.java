import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.*;

public class Main {

    private static final Pattern AT = Pattern.compile("(\\w+) is at ([+-]?\\d+),([+-]?\\d+)");
    private static final Pattern FROM = Pattern.compile("(\\w+) is ([+-]?\\d+),([+-]?\\d+) from (\\w+)");
    private static final Pattern BETWEEN = Pattern.compile("(\\w+) is between (\\w+) and (\\w+)");

    record Frac(BigInteger num, BigInteger den) {
        static final Frac ZERO = of(0);
        static final Frac ONE = of(1);

        static Frac of(long v) { return new Frac(BigInteger.valueOf(v), BigInteger.ONE); }
        static Frac of(String s) { return new Frac(new BigInteger(s), BigInteger.ONE); }

        static Frac reduced(BigInteger n, BigInteger d) {
            BigInteger g = n.gcd(d);
            if (d.signum() < 0) g = g.negate();
            return new Frac(n.divide(g), d.divide(g));
        }

        Frac add(Frac o) { return reduced(num.multiply(o.den).add(o.num.multiply(den)), den.multiply(o.den)); }
        Frac sub(Frac o) { return add(new Frac(o.num.negate(), o.den)); }
        Frac mul(Frac o) { return reduced(num.multiply(o.num), den.multiply(o.den)); }
        Frac div(Frac o) { return reduced(num.multiply(o.den), den.multiply(o.num)); }
        boolean isZero() { return num.signum() == 0; }

        @Override
        public String toString() {
            return den.equals(BigInteger.ONE) ? num.toString() : num + "/" + den;
        }
    }

    static class Equation {
        final Map<String, Frac> coef = new HashMap<>();
        Frac x = Frac.ZERO;
        Frac y = Frac.ZERO;

        void term(String name, Frac c) {
            Frac sum = coef.getOrDefault(name, Frac.ZERO).add(c);
            if (sum.isZero()) coef.remove(name);
            else coef.put(name, sum);
        }

        void addScaled(Equation other, Frac factor) {
            other.coef.forEach((name, c) -> term(name, c.mul(factor)));
            x = x.add(other.x.mul(factor));
            y = y.add(other.y.mul(factor));
        }

        void divide(Frac d) {
            coef.replaceAll((name, c) -> c.div(d));
            x = x.div(d);
            y = y.div(d);
        }
    }

    public static void main(String[] args) throws IOException {
        Map<String, Equation> solved = solve(Files.readAllLines(Path.of("input.txt")));

        System.out.println("1. rész (SHOVEL): " + location(solved, "SHOVEL"));
        System.out.println("2. rész (X): " + location(solved, "X"));
    }

    private static Equation parse(String line) {
        Equation e = new Equation();
        Matcher m;

        if ((m = AT.matcher(line)).matches()) {
            e.term(m.group(1), Frac.ONE);
            e.x = Frac.of(m.group(2));
            e.y = Frac.of(m.group(3));
        } else if ((m = FROM.matcher(line)).matches()) {
            e.term(m.group(1), Frac.ONE);
            e.term(m.group(4), Frac.of(-1));
            e.x = Frac.of(m.group(2));
            e.y = Frac.of(m.group(3));
        } else if ((m = BETWEEN.matcher(line)).matches()) {
            e.term(m.group(1), Frac.of(2));
            e.term(m.group(2), Frac.of(-1));
            e.term(m.group(3), Frac.of(-1));
        } else {
            throw new IllegalArgumentException("Ismeretlen sor: " + line);
        }
        return e;
    }

    private static Map<String, Equation> solve(List<String> lines) {
        Map<String, Equation> pivots = new HashMap<>();

        for (String line : lines) {
            if (line.isBlank()) continue;
            Equation e = parse(line.trim());

            for (String name : List.copyOf(e.coef.keySet())) {
                Equation p = pivots.get(name);
                if (p != null) e.addScaled(p, Frac.ZERO.sub(e.coef.get(name)));
            }
            if (e.coef.isEmpty()) continue;

            String pivot = e.coef.keySet().iterator().next();
            e.divide(e.coef.get(pivot));

            for (Equation other : pivots.values()) {
                Frac c = other.coef.get(pivot);
                if (c != null) other.addScaled(e, Frac.ZERO.sub(c));
            }
            pivots.put(pivot, e);
        }
        return pivots;
    }

    private static String location(Map<String, Equation> solved, String name) {
        Equation e = solved.get(name);
        if (e == null || e.coef.size() != 1) return "nem határozható meg";
        return e.x + "," + e.y;
    }
}