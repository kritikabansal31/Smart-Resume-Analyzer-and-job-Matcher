package com.resumeanalyzer.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/resume")
@CrossOrigin(origins = "*")
public class ResumeController {

    @Autowired
    private JdbcTemplate db;

    // ── GET /api/resume/{candidateId} ─────────────────────────────────────────
    @GetMapping("/{candidateId}")
    public ResponseEntity<Map<String,Object>> getResume(@PathVariable int candidateId) {
        var rows = db.queryForList(
            "SELECT resume_id, candidate_id, file_name, file_path, content " +
            "FROM resumes WHERE candidate_id = ?", candidateId);

        if (rows.isEmpty())
            return ResponseEntity.notFound().build();

        var row = rows.get(0);
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("id",          row.get("resume_id"));
        result.put("candidateId", row.get("candidate_id"));
        result.put("fileName",    row.get("file_name"));
        result.put("filePath",    row.get("file_path"));
        parseContent(result, (String) row.get("content"));
        return ResponseEntity.ok(result);
    }

    // ── POST /api/resume/{candidateId} ───────────────────────────────────────
    // Accepts resume fields as JSON (from the web form — no .txt file upload needed)
    @PostMapping("/{candidateId}")
    public ResponseEntity<Map<String,Object>> saveResume(
            @PathVariable int candidateId,
            @RequestBody Map<String,String> body) {

        String resumeName     = orEmpty(body.get("resumeName"));
        String resumeEmail    = orEmpty(body.get("resumeEmail"));
        String phone          = orEmpty(body.get("phone"));
        String location       = orEmpty(body.get("location"));
        String objective      = orEmpty(body.get("objective"));
        String education      = orEmpty(body.get("education"));
        String skills         = orEmpty(body.get("skills"));
        String experience     = orEmpty(body.get("experience"));
        String projects       = orEmpty(body.get("projects"));
        String certifications = orEmpty(body.get("certifications"));
        String fileName       = orEmpty(body.get("fileName"));
        if (fileName.isEmpty()) fileName = "web-upload.txt";

        if (skills.isEmpty())
            return bad("Skills field is required for matching.");

        String content =
            "NAME: "           + resumeName     + "\n" +
            "EMAIL: "          + resumeEmail    + "\n" +
            "PHONE: "          + phone          + "\n" +
            "LOCATION: "       + location       + "\n" +
            "OBJECTIVE: "      + objective      + "\n" +
            "EDUCATION: "      + education      + "\n" +
            "SKILLS: "         + skills         + "\n" +
            "EXPERIENCE: "     + experience     + "\n" +
            "PROJECTS: "       + projects       + "\n" +
            "CERTIFICATIONS: " + certifications;

        // Upsert — same as ResumeDAO.saveResume()
        Integer count = db.queryForObject(
            "SELECT COUNT(*) FROM resumes WHERE candidate_id = ?", Integer.class, candidateId);

        if (count != null && count > 0) {
            db.update("UPDATE resumes SET file_name=?, file_path=?, content=? WHERE candidate_id=?",
                      fileName, fileName, content, candidateId);
        } else {
            db.update("INSERT INTO resumes (candidate_id, file_name, file_path, content) VALUES (?,?,?,?)",
                      candidateId, fileName, fileName, content);
        }

        return ResponseEntity.ok(Map.of("message", "Resume saved successfully."));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void parseContent(Map<String,Object> out, String content) {
        if (content == null || content.isEmpty()) return;
        for (String line : content.split("\n")) {
            if      (line.startsWith("NAME: "))           out.put("resumeName",     line.substring(6).trim());
            else if (line.startsWith("EMAIL: "))          out.put("resumeEmail",    line.substring(7).trim());
            else if (line.startsWith("PHONE: "))          out.put("phone",          line.substring(7).trim());
            else if (line.startsWith("LOCATION: "))       out.put("location",       line.substring(10).trim());
            else if (line.startsWith("OBJECTIVE: "))      out.put("objective",      line.substring(11).trim());
            else if (line.startsWith("EDUCATION: "))      out.put("education",      line.substring(11).trim());
            else if (line.startsWith("SKILLS: "))         out.put("skills",         line.substring(8).trim());
            else if (line.startsWith("EXPERIENCE: "))     out.put("experience",     line.substring(12).trim());
            else if (line.startsWith("PROJECTS: "))       out.put("projects",       line.substring(10).trim());
            else if (line.startsWith("CERTIFICATIONS: ")) out.put("certifications", line.substring(16).trim());
        }
    }

    private String orEmpty(String s) { return s == null ? "" : s; }

    private ResponseEntity<Map<String,Object>> bad(String msg) {
        return ResponseEntity.badRequest().body(Map.of("error", msg));
    }
}
