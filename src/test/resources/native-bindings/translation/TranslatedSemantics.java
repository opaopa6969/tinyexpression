import org.unlaxer.tinyexpression.CalculationContext;

/** The Java to Rust translation range (issue #264), run by Java and by its Rust translation. */
public class TranslatedSemantics {
    private static final int LIMIT = 2147483647;
    private static final String BLOCK = """
        first
          second\tline   
        third \
        joined\s
        """;
    private long total = 10L;
    private byte small = -3;
    private char letter = 'A';
    private String label;

    public int overflow(int v) { return LIMIT + v; }
    public int divide(int a, int b) { return a / b; }
    public int remainder(int a, int b) { return a % b; }
    public long accumulate(long v) { total += v; return total; }
    public float floatMath(float a, float b) { return a / b + 0.1f; }
    public double doubleMath(double a) { return a * 3 % 2.5; }
    public int narrow(double v) { return (int) v; }
    public int narrowByte(float v) { return (byte) v; }
    public int shrink(int v) { small += v; return small; }
    public long longMath(long a) { return a * 1000000007L - (a / 3) + -9223372036854775808L; }
    public double mixed(int i, long l, float f) { return i / 2 + l / 2 + f / 2; }

    public int letters(String s) {
        char c = s.charAt(0);
        c += 2;
        letter++;
        return c + s.length() * 100 + letter * 10000;
    }

    public String describe(float f, double d, int i, boolean b) {
        return "f=" + f + ",d=" + d + ",i=" + i + ",b=" + b + ',' + (char) (letter + 1) + label + null;
    }

    public String block() { return BLOCK; }

    public String classify(int v) {
        String result;
        if (v < 0) {
            result = "negative";
        } else if (v == 0) {
            result = "zero";
        } else {
            result = v > 100 ? "large" : "small";
        }
        return result + (v % 2 == 0 ? 2 : 1.5f);
    }

    public String label(String s) {
        label = label == null ? s : label + s;
        return label;
    }

    public int labelLength() { return label.length(); }
    public boolean same(String a, String b) { return a.equals(b) && !a.isEmpty(); }
    public int units(String s) { return s.length(); }
    public boolean anyDigit(String s) { return s.chars().anyMatch(c -> c >= '0' && c <= '9'); }
    public boolean noSpace(String s) { return s.chars().noneMatch(c -> c == ' '); }

    public float fromContext(CalculationContext vars, float fallback) {
        if (vars.getNumber("x").isPresent()) {
            return vars.getNumber("x").get().floatValue() * 2;
        }
        return fallback;
    }

    public String flag(CalculationContext vars) { return "flag=" + vars.getBoolean("on").orElse(false); }
    public float missing(CalculationContext vars) { return vars.getNumber("absent").get().floatValue(); }

    public Object boxed(int v) {
        Object o;
        if (v > 0) {
            o = v;
        } else {
            o = "non-positive";
        }
        return o;
    }

    public String objectText(Object o) { return o == null ? "none" : o.toString(); }

    public float check(float v) {
        if (v < 0) throw new IllegalArgumentException("negative: " + v);
        return v;
    }
}
