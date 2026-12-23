import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import vn.scamshield.domain.RuleEngine;
import vn.scamshield.domain.ScanResult;

// Bridge Kotlin's mangled Result-returning method without modifying production code.
class Rules {
    public static void main(String[] args) throws Exception {
        RuleEngine rules = new RuleEngine();
        var analyze = Arrays.stream(RuleEngine.class.getDeclaredMethods())
            .filter(m -> m.getName().startsWith("analyzeText-")).findFirst().orElseThrow();
        var input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        for (String line; (line = input.readLine()) != null; ) {
            Object value = analyze.invoke(rules, line);
            if (!(value instanceof ScanResult result)) throw new IOException("Unexpected input format");
            System.out.println(result.getScore() >= 35 ? 1 : 0);
        }
    }
}
