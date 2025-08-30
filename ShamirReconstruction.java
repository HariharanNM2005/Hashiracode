import java.math.BigInteger;
import java.util.*;
import java.io.*;

public class ShamirReconstruction {
    public static void main(String[] args) throws Exception {
        // ✅ Choose input file
        String filename = "input1.json";   // or "input2.json"
        
        // ✅ Read file content into a String
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line.trim());
            }
        }
        String input = sb.toString();

        // ✅ Parse JSON-like string (custom parser for this problem)
        Map<String, Map<String, String>> data = parseInput(input);

        // ✅ Extract k value
        int k = Integer.parseInt(data.get("keys").get("k"));

        List<Integer> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        for (String key : data.keySet()) {
            if (key.equals("keys")) continue;
            int x = Integer.parseInt(key);
            int base = Integer.parseInt(data.get(key).get("base"));
            BigInteger y = new BigInteger(data.get(key).get("value"), base);
            xs.add(x);
            ys.add(y);
        }

        // ✅ Take first k points
        List<Integer> xVals = xs.subList(0, k);
        List<BigInteger> yVals = ys.subList(0, k);

        BigInteger secret = lagrangeInterpolationAtZero(xVals, yVals);
        System.out.println("Secret: " + secret);
    }

    // ✅ Minimal parser (for this problem only)
    static Map<String, Map<String, String>> parseInput(String input) {
        Map<String, Map<String, String>> result = new LinkedHashMap<>();

        input = input.trim();
        input = input.substring(1, input.length() - 1).trim(); // remove outer { }

        String[] entries = input.split("},");
        for (String entry : entries) {
            entry = entry.replace("{", "").replace("}", "").trim();
            String[] parts = entry.split(":", 2);
            String key = parts[0].replace("\"", "").trim();

            Map<String, String> innerMap = new HashMap<>();
            if (parts.length > 1 && (parts[1].contains("base") || parts[1].contains("n") || parts[1].contains("k"))) {
                String[] fields = parts[1].split(",");
                for (String f : fields) {
                    String[] kv = f.split(":");
                    if (kv.length == 2) {
                        String kfield = kv[0].replace("\"", "").trim();
                        String vfield = kv[1].replace("\"", "").trim();
                        innerMap.put(kfield, vfield);
                    }
                }
            }
            result.put(key, innerMap);
        }
        return result;
    }

    // ✅ Lagrange Interpolation
    static BigInteger lagrangeInterpolationAtZero(List<Integer> xs, List<BigInteger> ys) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < xs.size(); i++) {
            BigInteger term = ys.get(i);
            for (int j = 0; j < xs.size(); j++) {
                if (i == j) continue;
                BigInteger numerator = BigInteger.valueOf(-xs.get(j));
                BigInteger denominator = BigInteger.valueOf(xs.get(i) - xs.get(j));
                term = term.multiply(numerator).divide(denominator);
            }
            result = result.add(term);
        }
        return result;
    }
}
