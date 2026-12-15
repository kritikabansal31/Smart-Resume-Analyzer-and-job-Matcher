package com.resumeanalyzer.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;
@RestController
@RequestMapping("/api/match")
@CrossOrigin(origins = "*")
public class MatchController {

    @Autowired
    private JdbcTemplate db;

    // ── POST /api/match ───────────────────────────────────────────────────────
    // Body: { candidateId, jobId }
    @PostMapping
    public ResponseEntity<Map<String,Object>> runMatch(@RequestBody Map<String,Object> body) {
        int candidateId = intOf(body.get("candidateId"));
        int jobId       = intOf(body.get("jobId"));

        // Fetch resume skills
        var resumeRows = db.queryForList(
            "SELECT content FROM resumes WHERE candidate_id = ?", candidateId);
        if (resumeRows.isEmpty())
            return bad("No resume found for this candidate. Please upload a resume first.");

        String resumeSkills = extractSkillsFromContent((String) resumeRows.get(0).get("content"));

        // Fetch job required skills
        var jobRows = db.queryForList(
            "SELECT description FROM jobs WHERE job_id = ?", jobId);
        if (jobRows.isEmpty())
            return bad("Job not found.");

        String requiredSkills = extractSkillsFromDescription((String) jobRows.get(0).get("description"));

        // Calculate match (same logic as JobMatcher.calculateMatch)
        Set<String> candidateSet = normSet(resumeSkills);
        List<String> requiredList = normList(requiredSkills);

        List<String> matched = requiredList.stream()
            .filter(candidateSet::contains).distinct().collect(Collectors.toList());
        List<String> missing = requiredList.stream()
            .filter(s -> !candidateSet.contains(s)).collect(Collectors.toList());

        double pct = requiredList.isEmpty() ? 0.0
            : Math.round((double) matched.size() / requiredList.size() * 10000.0) / 100.0;

        String missingStr = String.join(", ", missing);

        // Upsert match result
        var existing = db.queryForList(
            "SELECT match_id FROM match_results WHERE candidate_id=? AND job_id=?",
            candidateId, jobId);

        if (!existing.isEmpty()) {
            db.update("UPDATE match_results SET matching_score=?, missing_skills=? " +
                      "WHERE candidate_id=? AND job_id=?",
                      pct, missingStr, candidateId, jobId);
        } else {
            db.update("INSERT INTO match_results (candidate_id,job_id,matching_score,matched_skills,total_skills,missing_skills) " +
                      "VALUES (?,?,?,0,0,?)",
                      candidateId, jobId, pct, missingStr);
        }

        return ResponseEntity.ok(Map.of(
            "matchPercentage", pct,
            "matchedSkills",   String.join(", ", matched),
            "missingSkills",   missingStr.isEmpty() ? "None" : missingStr,
            "resumeSkills",    resumeSkills,
            "requiredSkills",  requiredSkills,
            "message",         "Match calculated and saved."
        ));
    }

    // ── GET /api/match/history/{candidateId} ──────────────────────────────────
    @GetMapping("/history/{candidateId}")
    public List<Map<String,Object>> history(@PathVariable int candidateId) {
        var rows = db.queryForList(
            "SELECT mr.match_id, mr.job_id, mr.matching_score, mr.missing_skills, " +
            "       j.job_title, j.description, " +
            "       c.full_name " +
            "FROM match_results mr " +
            "JOIN jobs j ON mr.job_id = j.job_id " +
            "JOIN candidates c ON mr.candidate_id = c.candidate_id " +
            "WHERE mr.candidate_id = ? ORDER BY mr.matching_score DESC",
            candidateId);

        List<Map<String,Object>> result = new ArrayList<>();
        for (var row : rows) {
            String required = extractSkillsFromDescription((String) row.get("description"));
            // Derive resume skills for this candidate
            var res = db.queryForList("SELECT content FROM resumes WHERE candidate_id=?", candidateId);
            String resumeSkills = res.isEmpty() ? "" : extractSkillsFromContent((String) res.get(0).get("content"));
            String matchedSkills = deriveMatched(resumeSkills, required);
            String missing = orEmpty((String) row.get("missing_skills"));

            Map<String,Object> entry = new LinkedHashMap<>();
            entry.put("candidateName",    row.get("full_name"));
            entry.put("jobTitle",         row.get("job_title"));
            entry.put("matchPercentage",  row.get("matching_score"));
            entry.put("matchedSkills",    matchedSkills.isEmpty() ? "None" : matchedSkills);
            entry.put("missingSkills",    missing.isEmpty() ? "None" : missing);
            result.add(entry);
        }
        return result;
    }

    // ── GET /api/match/rankings/{jobId} ──────────────────────────────────────
    @GetMapping("/rankings/{jobId}")
    public ResponseEntity<Map<String,Object>> rankings(@PathVariable int jobId) {
        var jobRows = db.queryForList(
            "SELECT job_title, description FROM jobs WHERE job_id=?", jobId);
        if (jobRows.isEmpty())
            return ResponseEntity.notFound().build();

        String jobTitle    = (String) jobRows.get(0).get("job_title");
        String requiredSkills = extractSkillsFromDescription((String) jobRows.get(0).get("description"));

        var rows = db.queryForList(
            "SELECT mr.candidate_id, mr.matching_score, mr.missing_skills, c.full_name " +
            "FROM match_results mr " +
            "JOIN candidates c ON mr.candidate_id = c.candidate_id " +
            "WHERE mr.job_id = ? ORDER BY mr.matching_score DESC",
            jobId);

        List<Map<String,Object>> rankings = new ArrayList<>();
        int rank = 1;
        for (var row : rows) {
            int cid = intOf(row.get("candidate_id"));
            var res = db.queryForList("SELECT content FROM resumes WHERE candidate_id=?", cid);
            String resumeSkills = res.isEmpty() ? "" : extractSkillsFromContent((String) res.get(0).get("content"));
            String matchedSkills = deriveMatched(resumeSkills, requiredSkills);
            String missing = orEmpty((String) row.get("missing_skills"));

            Map<String,Object> entry = new LinkedHashMap<>();
            entry.put("rank",          rank++);
            entry.put("candidateName", row.get("full_name"));
            entry.put("matchPct",      row.get("matching_score"));
            entry.put("matchedSkills", matchedSkills.isEmpty() ? "None" : matchedSkills);
            entry.put("missingSkills", missing.isEmpty() ? "None" : missing);
            rankings.add(entry);
        }

        return ResponseEntity.ok(Map.of("jobTitle", jobTitle, "rankings", rankings));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private String extractSkillsFromContent(String content) {
        if (content == null) return "";
        for (String line : content.split("\n")) {
            if (line.startsWith("SKILLS: ")) return line.substring(8).trim();
        }
        return "";
    }

    private String extractSkillsFromDescription(String packed) {
        if (packed == null) return "";
        if (packed.startsWith("SKILLS:") && packed.contains("\nDESC:")) {
            return packed.substring(7, packed.indexOf("\nDESC:")).trim();
        }
        return "";
    }

    private Set<String> normSet(String csv) {
        if (csv == null || csv.isEmpty()) return Set.of();
        return Arrays.stream(csv.toLowerCase().split(","))
            .map(String::trim).filter(s -> !s.isEmpty())
            .collect(Collectors.toSet());
    }

    private List<String> normList(String csv) {
        if (csv == null || csv.isEmpty()) return List.of();
        return Arrays.stream(csv.toLowerCase().split(","))
            .map(String::trim).filter(s -> !s.isEmpty())
            .distinct().collect(Collectors.toList());
    }

    private String deriveMatched(String resumeSkills, String requiredSkills) {
        Set<String> cSet = normSet(resumeSkills);
        return normList(requiredSkills).stream()
            .filter(cSet::contains).collect(Collectors.joining(", "));
    }

    private int intOf(Object o) {
        if (o instanceof Integer) return (Integer) o;
        if (o instanceof Number)  return ((Number) o).intValue();
        return Integer.parseInt(o.toString());
    }

    private String orEmpty(String s) { return s == null ? "" : s; }

    private ResponseEntity<Map<String,Object>> bad(String msg) {
        return ResponseEntity.badRequest().body(Map.of("error", msg));
    }
}
