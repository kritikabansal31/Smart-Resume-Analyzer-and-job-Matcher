import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Parses plain-text resume documents and extracts candidate details:
 * personal information, career objective, education, skills, experience,
 * projects, and certifications.
 */
public class ResumeParser {

    private static final List<String> SECTION_HEADINGS = Arrays.asList(
        "name:", "email:", "phone:", "location:", "objective:", "objective",
        "education:", "education", "skills:", "skills", "experience:",
        "experience", "work experience", "projects:", "projects",
        "certifications:", "certifications"
    );

    private static final String[] COMMON_SKILLS = {
        "java", "python", "c++", "c#", "javascript", "typescript", "html", "css",
        "sql", "mysql", "postgresql", "mongodb", "spring", "spring boot", "hibernate",
        "react", "angular", "vue", "nodejs", "git", "linux", "docker", "kubernetes",
        "aws", "azure", "gcp", "machine learning", "deep learning", "rest api", "oop", "jdbc"
    };

    public String readFile(String filePath) {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append(System.lineSeparator());
            }
        } catch (IOException e) {
            System.err.println("File read error: " + e.getMessage());
            return "";
        }
        return builder.toString().trim();
    }

    private boolean isKnownHeading(String line) {
        String lower = line.toLowerCase().trim();
        return SECTION_HEADINGS.stream().anyMatch(h -> lower.startsWith(h) || lower.equals(h));
    }

    private String extractSingleLine(String text, String prefix) {
        if (text == null || text.isEmpty()) return "";
        for (String line : text.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (trimmed.toLowerCase().startsWith(prefix.toLowerCase())) {
                int colonIdx = trimmed.indexOf(":");
                if (colonIdx >= 0 && colonIdx < trimmed.length() - 1) {
                    return trimmed.substring(colonIdx + 1).trim();
                }
            }
        }
        return "";
    }

    private List<String> extractSectionBlock(String text, List<String> headers) {
        List<String> collected = new ArrayList<>();
        if (text == null || text.isEmpty()) return collected;

        String[] lines = text.split("\\r?\\n");
        boolean inside = false;

        for (String line : lines) {
            String trimmed = line.trim();
            String lower = trimmed.toLowerCase();

            boolean matchesHeader = headers.stream().anyMatch(h -> lower.startsWith(h) || lower.equals(h));
            if (matchesHeader) {
                inside = true;
                // If there's content on the same line after colon, capture it
                int colon = trimmed.indexOf(":");
                if (colon >= 0 && colon < trimmed.length() - 1) {
                    String rest = trimmed.substring(colon + 1).trim();
                    if (!rest.isEmpty()) collected.add(rest);
                }
                continue;
            }

            if (inside) {
                if (isKnownHeading(lower)) {
                    break;
                }
                if (!trimmed.isEmpty()) {
                    collected.add(trimmed);
                }
            }
        }
        return collected;
    }

    public String extractName(String text) {
        String name = extractSingleLine(text, "name:");
        if (!name.isEmpty()) return name;

        // Fallback: Check first non-empty line
        for (String line : text.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !isKnownHeading(trimmed) && !trimmed.contains("@")) {
                return trimmed;
            }
        }
        return "Not found";
    }

    public String extractEmail(String text) {
        String email = extractSingleLine(text, "email:");
        if (!email.isEmpty()) return email;

        for (String line : text.split("\\r?\\n")) {
            for (String word : line.split("\\s+")) {
                if (word.contains("@") && word.contains(".")) {
                    return word.replaceAll("[^a-zA-Z0-9@._-]", "");
                }
            }
        }
        return "Not found";
    }

    public String extractPhone(String text) {
        String phone = extractSingleLine(text, "phone:");
        return phone.isEmpty() ? "Not found" : phone;
    }

    public String extractLocation(String text) {
        String loc = extractSingleLine(text, "location:");
        return loc.isEmpty() ? "Not found" : loc;
    }

    public String extractObjective(String text) {
        String single = extractSingleLine(text, "objective:");
        if (!single.isEmpty()) return single;

        List<String> lines = extractSectionBlock(text, Arrays.asList("objective:", "objective", "summary:"));
        return lines.isEmpty() ? "Not found" : String.join(" ", lines);
    }

    public String extractEducation(String text) {
        String single = extractSingleLine(text, "education:");
        if (!single.isEmpty()) return single;

        List<String> lines = extractSectionBlock(text, Arrays.asList("education:", "education", "academic background"));
        if (!lines.isEmpty()) return String.join(" | ", lines);

        String lower = text.toLowerCase();
        String[] degreeKeywords = { "b.tech", "b.e", "bachelor", "master", "m.tech", "mca", "bca", "bsc", "degree", "university" };
        for (String k : degreeKeywords) {
            if (lower.contains(k)) return "Identified degree background (" + k + ")";
        }
        return "Not found";
    }

    public String extractSkills(String text) {
        String single = extractSingleLine(text, "skills:");
        if (!single.isEmpty()) return single.toLowerCase();

        List<String> lines = extractSectionBlock(text, Arrays.asList("skills:", "skills", "technical skills:"));
        if (!lines.isEmpty()) {
            List<String> result = new ArrayList<>();
            for (String item : lines) {
                for (String s : item.split(",")) {
                    String trimmed = s.trim().toLowerCase();
                    if (!trimmed.isEmpty()) result.add(trimmed);
                }
            }
            return String.join(", ", result);
        }

        return scanKeywordFallback(text);
    }

    private String scanKeywordFallback(String text) {
        Set<String> matched = new HashSet<>();
        String lower = text.toLowerCase();
        for (String skill : COMMON_SKILLS) {
            if (lower.contains(skill)) {
                matched.add(skill);
            }
        }
        return String.join(", ", matched);
    }

    public String extractExperience(String text) {
        String single = extractSingleLine(text, "experience:");
        if (!single.isEmpty()) return single;

        List<String> lines = extractSectionBlock(text, Arrays.asList("experience:", "experience", "work experience"));
        return lines.isEmpty() ? "Fresher / Not specified" : String.join(" | ", lines);
    }

    public String extractProjects(String text) {
        List<String> lines = extractSectionBlock(text, Arrays.asList("projects:", "projects", "key projects:"));
        return lines.isEmpty() ? "Not found" : String.join(" | ", lines);
    }

    public String extractCertifications(String text) {
        List<String> lines = extractSectionBlock(text, Arrays.asList("certifications:", "certifications"));
        return lines.isEmpty() ? "Not found" : String.join(" | ", lines);
    }
}
