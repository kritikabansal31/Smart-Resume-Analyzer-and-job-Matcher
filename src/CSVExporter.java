import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CSVExporter {

    private static final String FILE_NAME = "matching_report.csv";

    public String exportMatchingResults(List<CSVRow> rows) {
        if (rows == null || rows.isEmpty()) {
            System.out.println("No matching results available to export.");
            return null;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            writer.write("Candidate Name,Job Name,Match Percentage,Matched Skills,Missing Skills");
            writer.newLine();

            for (CSVRow row : rows) {
                writer.write(
                    escapeCsv(row.candidateName) + "," +
                    escapeCsv(row.jobName)        + "," +
                    String.format("%.2f%%", row.matchPercentage) + "," +
                    escapeCsv(row.matchedSkills)  + "," +
                    escapeCsv(row.missingSkills)
                );
                writer.newLine();
            }

            return FILE_NAME;

        } catch (IOException e) {
            System.err.println("CSV export failed: " + e.getMessage());
            return null;
        }
    }

    public String deriveMatchedSkills(String resumeSkills, String requiredSkills) {
        if (resumeSkills == null)   resumeSkills   = "";
        if (requiredSkills == null) requiredSkills = "";

        Set<String> candidateSet = new HashSet<>(Arrays.asList(
            resumeSkills.toLowerCase().split(",")
        ));
        candidateSet = candidateSet.stream()
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toSet());

        List<String> matched = Arrays.stream(requiredSkills.toLowerCase().split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .filter(candidateSet::contains)
            .distinct()
            .collect(Collectors.toList());

        return String.join(", ", matched);
    }

    private String escapeCsv(String value) {
        if (value == null) value = "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    public static class CSVRow {
        public final String candidateName;
        public final String jobName;
        public final double matchPercentage;
        public final String matchedSkills;
        public final String missingSkills;

        public CSVRow(String candidateName, String jobName,
                      double matchPercentage, String matchedSkills, String missingSkills) {
            this.candidateName   = candidateName;
            this.jobName         = jobName;
            this.matchPercentage = matchPercentage;
            this.matchedSkills   = matchedSkills;
            this.missingSkills   = missingSkills;
        }
    }
}
