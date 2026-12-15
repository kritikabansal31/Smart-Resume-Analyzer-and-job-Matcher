package com.resumeanalyzer.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")
public class JobController {

    @Autowired
    private JdbcTemplate db;

    // ── GET /api/jobs ─────────────────────────────────────────────────────────
    @GetMapping
    public List<Map<String,Object>> getAllJobs() {
        var rows = db.queryForList(
            "SELECT job_id, job_title, description FROM jobs WHERE status = 'active'");
        List<Map<String,Object>> result = new ArrayList<>();
        for (var row : rows) {
            result.add(unpackJob(row));
        }
        return result;
    }

    // ── GET /api/jobs/{id} ────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<Map<String,Object>> getJob(@PathVariable int id) {
        var rows = db.queryForList(
            "SELECT job_id, job_title, description FROM jobs WHERE job_id = ?", id);
        if (rows.isEmpty())
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(unpackJob(rows.get(0)));
    }

    // ── POST /api/jobs ────────────────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<Map<String,Object>> addJob(@RequestBody Map<String,String> body) {
        String title  = orEmpty(body.get("jobTitle")).trim();
        String skills = orEmpty(body.get("requiredSkills")).trim();
        String desc   = orEmpty(body.get("description")).trim();

        if (title.isEmpty())  return bad("Job title is required.");
        if (skills.isEmpty()) return bad("Required skills are required.");

        String packed = "SKILLS:" + skills + "\nDESC:" + desc;
        db.update(
            "INSERT INTO jobs (job_title, description, created_by, status) VALUES (?, ?, 1, 'active')",
            title, packed);

        return ResponseEntity.ok(Map.of("message", "Job posted successfully."));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private Map<String,Object> unpackJob(Map<String,Object> row) {
        Map<String,Object> job = new LinkedHashMap<>();
        job.put("id",        row.get("job_id"));
        job.put("jobTitle",  row.get("job_title"));

        String packed = (String) row.get("description");
        if (packed != null && packed.startsWith("SKILLS:") && packed.contains("\nDESC:")) {
            int idx = packed.indexOf("\nDESC:");
            job.put("requiredSkills", packed.substring(7, idx).trim());
            job.put("description",    packed.substring(idx + 6).trim());
        } else {
            job.put("requiredSkills", "");
            job.put("description",    packed == null ? "" : packed);
        }
        return job;
    }

    private String orEmpty(String s) { return s == null ? "" : s; }

    private ResponseEntity<Map<String,Object>> bad(String msg) {
        return ResponseEntity.badRequest().body(Map.of("error", msg));
    }
}
