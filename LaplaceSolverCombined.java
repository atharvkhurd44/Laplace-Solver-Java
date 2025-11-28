import java.util.*;

public class LaplaceSolverCombined {

    // =====================================================
    // BASIC LAPLACE TRANSFORMS
    // =====================================================

    static String L_constant(double c) {
        return c + "/s";
    }

    static String L_power(int n) {
        long f = 1;
        for (int i = 1; i <= n; i++) f *= i;
        return f + "/s^" + (n + 1);
    }

    static String L_sin(double a) {
        return a + "/(s^2+" + (a * a) + ")";
    }

    static String L_cos(double a) {
        return "s/(s^2+" + (a * a) + ")";
    }

    // =====================================================
    // SYMBOLIC DERIVATIVE (FORMAL)
    // =====================================================

    static String derivative(String F) {
        return "d/ds(" + F + ")";
    }

    static String multiplyByTPower(String F, int n) {
        String result = F;
        for (int i = 0; i < n; i++)
            result = "-(" + derivative(result) + ")";
        return result;
    }

    // =====================================================
    // UTILITIES
    // =====================================================

    static String stripOuter(String s) {
        s = s.trim();
        while (s.startsWith("(") && s.endsWith(")")) {
            int lvl = 0;
            boolean ok = true;
            for (int i = 0; i < s.length(); i++) {
                if (s.charAt(i) == '(') lvl++;
                if (s.charAt(i) == ')') lvl--;
                if (lvl == 0 && i < s.length() - 1) {
                    ok = false;
                    break;
                }
            }
            if (ok) s = s.substring(1, s.length() - 1);
            else break;
        }
        return s;
    }

    // =====================================================
    // MAIN PARSER
    // =====================================================

    static String parse(String e) {

        e = stripOuter(e.replace(" ", ""));

        // block division by t
        if (e.contains("/t"))
            return "INVALID (division by t not supported)";

        // addition
        int lvl = 0;
        for (int i = 0; i < e.length(); i++) {
            char c = e.charAt(i);
            if (c == '(') lvl++;
            if (c == ')') lvl--;
            if (c == '+' && lvl == 0)
                return "(" + parse(e.substring(0, i)) + ")+(" + parse(e.substring(i + 1)) + ")";
        }

        // multiplication (multiple *)
        List<String> parts = new ArrayList<>();
        lvl = 0;
        int last = 0;
        for (int i = 0; i < e.length(); i++) {
            char c = e.charAt(i);
            if (c == '(') lvl++;
            if (c == ')') lvl--;
            if (c == '*' && lvl == 0) {
                parts.add(e.substring(last, i));
                last = i + 1;
            }
        }
        if (!parts.isEmpty()) {
            parts.add(e.substring(last));

            // handle t^n * f(t)
            if (parts.get(0).matches("t\\^[0-9]+")) {
                int n = Integer.parseInt(parts.get(0).substring(2));
                return multiplyByTPower(parse(String.join("*", parts.subList(1, parts.size()))), n);
            }

            // handle t * f(t)
            if (parts.get(0).equals("t")) {
                return multiplyByTPower(parse(String.join("*", parts.subList(1, parts.size()))), 1);
            }

            // sin*cos identity
            if (parts.size() == 2 &&
                    parts.get(0).matches("sin\\([0-9]+t\\)") &&
                    parts.get(1).matches("cos\\([0-9]+t\\)")) {

                int a = Integer.parseInt(parts.get(0).replaceAll("[^0-9]", ""));
                int b = Integer.parseInt(parts.get(1).replaceAll("[^0-9]", ""));
                return "(1/2)*( " + parse("sin(" + (a + b) + "t)") +
                        " + " + parse("sin(" + Math.abs(a - b) + "t)") + " )";
            }

            String r = parse(parts.get(0));
            for (int i = 1; i < parts.size(); i++)
                r = "(" + r + ")*(" + parse(parts.get(i)) + ")";
            return r;
        }

        // basic terms
        if (e.matches("[0-9]+"))
            return L_constant(Double.parseDouble(e));

        if (e.matches("t\\^[0-9]+"))
            return L_power(Integer.parseInt(e.substring(2)));

        if (e.matches("sin\\([0-9]+t\\)"))
            return L_sin(Double.parseDouble(e.substring(4, e.indexOf('t'))));

        if (e.matches("cos\\([0-9]+t\\)"))
            return L_cos(Double.parseDouble(e.substring(4, e.indexOf('t'))));

        return "INVALID";
    }

    // =====================================================
    // MAIN
    // =====================================================

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        System.out.println("====== COMBINED LAPLACE TRANSFORM SOLVER ======");

        while (true) {
            System.out.print("\nEnter f(t) or 'exit': ");
            String input = sc.nextLine();

            if (input.equalsIgnoreCase("exit"))
                break;

            String result = parse(input);
            System.out.println("L{ " + input + " } = " + result);
        }
    }
}
