import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class JobMatcher {

    public MatchResult calculateMatch(int candidateId, int jobId, String resumeSkills, String jobSkills) {
        if (resumeSkills == null) resumeSkills = "";
        if (jobSkills == null) jobSkills = "";

        Set<String> candidateSkillSet = Arrays.stream(resumeSkills.toLowerCase().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        List<String> requiredSkillList = Arrays.stream(jobSkills.toLowerCase().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.toList());

        List<String> matchedSkills = requiredSkillList.stream()
                .filter(candidateSkillSet::contains)
                .collect(Collectors.toList());

        List<String> missingSkillsList = requiredSkillList.stream()
                .filter(skill -> !candidateSkillSet.contains(skill))
                .collect(Collectors.toList());

        double matchPercentage = 0.0;
        if (!requiredSkillList.isEmpty()) {
            matchPercentage = ((double) matchedSkills.size() / requiredSkillList.size()) * 100.0;
            matchPercentage = Math.round(matchPercentage * 100.0) / 100.0;
        }

        String missingSkillsFormatted = String.join(", ", missingSkillsList);
        return new MatchResult(candidateId, jobId, matchPercentage, missingSkillsFormatted);
    }

    public void demonstrateStreamOperations(ArrayList<MatchResult> results) {
        System.out.println("\n=== Analytical Summary (Stream Operations) ===");

        if (results == null || results.isEmpty()) {
            System.out.println("No matching records available for analysis.");
            return;
        }

        System.out.println("\n[Stream Filter] Candidates with > 50% Job Match:");
        results.stream()
               .filter(r -> r.getMatchPercentage() > 50.0)
               .forEach(r -> System.out.printf("  Candidate #%d | Score: %.2f%%\n", r.getCandidateId(), r.getMatchPercentage()));

        System.out.println("\n[Stream Map] Extracted Score Distribution:");
        results.stream()
               .map(r -> String.format("%.2f%%", r.getMatchPercentage()))
               .forEach(score -> System.out.println("  Score: " + score));

        System.out.println("\n[Stream Sorted] Ranked Candidate Matches (Ascending):");
        results.stream()
               .sorted((a, b) -> Double.compare(a.getMatchPercentage(), b.getMatchPercentage()))
               .forEach(r -> System.out.printf("  Candidate #%d | Score: %.2f%%\n", r.getCandidateId(), r.getMatchPercentage()));

        System.out.println("\n[Stream Distinct] Unique Compatibility Thresholds:");
        results.stream()
               .map(MatchResult::getMatchPercentage)
               .distinct()
               .forEach(p -> System.out.printf("  Threshold: %.2f%%\n", p));

        System.out.println("\n[Stream Limit] Top Candidates (Limit 3):");
        results.stream()
               .sorted((a, b) -> Double.compare(b.getMatchPercentage(), a.getMatchPercentage()))
               .limit(3)
               .forEach(r -> System.out.printf("  Candidate #%d | Score: %.2f%%\n", r.getCandidateId(), r.getMatchPercentage()));

        System.out.println("\n[Stream Skip] Candidates Excluding Rank #1 (Skip 1):");
        results.stream()
               .sorted((a, b) -> Double.compare(b.getMatchPercentage(), a.getMatchPercentage()))
               .skip(1)
               .forEach(r -> System.out.printf("  Candidate #%d | Score: %.2f%%\n", r.getCandidateId(), r.getMatchPercentage()));
    }
}
