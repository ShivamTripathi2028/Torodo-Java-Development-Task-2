import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class MilkSlipCertificateTask {
    public static void main(String[] args) throws IOException {
        Path file = args.length > 0 ? Path.of(args[0]) : Path.of("data/golden_cases.csv");
        BigDecimal total = BigDecimal.ZERO;
        int acceptedCount = 0;
        int rejectedCount = 0;

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                System.out.println("The CSV file is empty.");
                return;
            }
            List<String> headers = parseCsvLine(headerLine);
            String line;
            System.out.println("Task 2: Milk Slip Pricing Engine");
            System.out.println("\nACCEPTED MILK — amount comparison");
            System.out.println("Case | Calculated amount | Expected amount | Result");

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                List<String> fields = parseCsvLine(line);
                if (fields.size() != headers.size()) {
                    System.out.println("Skipped malformed CSV row: " + line);
                    continue;
                }

                String status = value(headers, fields, "expected_status");
                if ("ACCEPTED".equals(status)) {
                    BigDecimal litres = new BigDecimal(value(headers, fields, "litres"))
                            .setScale(1, RoundingMode.HALF_UP);
                    BigDecimal rate = new BigDecimal(value(headers, fields, "expected_rate"));
                    BigDecimal calculated = litres.multiply(rate)
                            .setScale(2, RoundingMode.HALF_UP);
                    String expected = value(headers, fields, "expected_amount");
                    boolean matches = calculated.compareTo(new BigDecimal(expected)) == 0;

                    System.out.printf("%s | %s | %s | %s%n",
                            value(headers, fields, "case_id"), calculated.toPlainString(),
                            expected, matches ? "OK" : "WRONG");
                    total = total.add(calculated);
                    acceptedCount++;
                } else {
                    rejectedCount++;
                }
            }
        }

        System.out.println("\nREFUSED / NOT ACCEPTED MILK");
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            List<String> headers = parseCsvLine(reader.readLine());
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                List<String> fields = parseCsvLine(line);
                if (fields.size() != headers.size()) continue;
                String status = value(headers, fields, "expected_status");
                if (!"ACCEPTED".equals(status)) {
                    System.out.printf("%s | %s | %s%n",
                            value(headers, fields, "case_id"), status,
                            value(headers, fields, "why"));
                }
            }
        }

        System.out.println("\nTOTAL");
        System.out.println("Accepted rows: " + acceptedCount);
        System.out.println("Not accepted rows: " + rejectedCount);
        System.out.println("Total amount: Rs. " + total.setScale(2, RoundingMode.HALF_UP).toPlainString());
        System.out.println("\nHow to run: compile with javac and run with the CSV file path.");
        System.out.println("BigDecimal is used because decimal rupee calculations must be exact; "
                + "double can introduce binary floating-point rounding errors.");
    }

    private static String value(List<String> headers, List<String> fields, String name) {
        return fields.get(headers.indexOf(name)).trim();
    }

    // Small CSV parser that supports quoted fields and commas inside quoted text.
    private static List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                values.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        values.add(field.toString());
        return values;
    }
}
