
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ApiServer {

    private static final int PORT = 8080;

    private static final CandidateDAO candidateDAO = new CandidateDAO();
    private static final JobDAO jobDAO = new JobDAO();
    private static final ResumeDAO resumeDAO = new ResumeDAO();
    private static final MatchResultDAO matchDAO = new MatchResultDAO();

    public static void main(String[] args) throws IOException {

        DatabaseSetup.createTables();

        HttpServer server = HttpServer.create(
            new InetSocketAddress(PORT), 0
        );

        server.createContext("/api/register", ApiServer::handleRegister);
        server.createContext("/api/login", ApiServer::handleLogin);
        server.createContext("/api/resume", ApiServer::handleResume);
        server.createContext("/api/jobs", ApiServer::handleJobs);
        server.createContext("/api/match", ApiServer::handleMatch);
        server.createContext("/api/history", ApiServer::handleHistory);
        server.createContext("/api/ranking", ApiServer::handleRanking);

        server.setExecutor(null);
        server.start();

        System.out.println("=========================================");
        System.out.println(" Smart Resume Analyzer - API Server");
        System.out.println("=========================================");
        System.out.println("Listening on http://localhost:" + PORT);
        System.out.println("Press Ctrl+C to stop.");
    }

    // COMMON CORS AND METHOD HANDLER

    private static boolean allowMethods(
        HttpExchange ex, String... allowedMethods
    ) throws IOException {

        addCorsHeaders(ex);

        String method = ex.getRequestMethod();

        if (method.equalsIgnoreCase("OPTIONS")) {
            ex.sendResponseHeaders(204, -1);
            ex.close();
            return false;
        }

        for (String allowed : allowedMethods) {
            if (method.equalsIgnoreCase(allowed)) {
                return true;
            }
        }

        sendJson(ex, 405,
            "{\"error\":\"Method not allowed.\"}");
        return false;
    }

    private static void addCorsHeaders(HttpExchange ex) {

        ex.getResponseHeaders().set(
            "Access-Control-Allow-Origin", "*"
        );

        ex.getResponseHeaders().set(
            "Access-Control-Allow-Methods",
            "GET, POST, OPTIONS"
        );

        ex.getResponseHeaders().set(
            "Access-Control-Allow-Headers",
            "Content-Type"
        );
    }

    // REGISTER

    private static void handleRegister(HttpExchange ex)
        throws IOException {

        if (!allowMethods(ex, "POST")) return;

        String body = readBody(ex);

        String name = jsonField(body, "name");
        String email = jsonField(body, "email");
        String password = jsonField(body, "password");

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            sendJson(ex, 400,
                "{\"error\":\"Name, email and password are required.\"}");
            return;
        }

        if (candidateDAO.isEmailRegistered(email)) {
            sendJson(ex, 409,
                "{\"error\":\"This email is already registered. Please login.\"}");
            return;
        }

        Candidate candidate = new Candidate(name, email, password);

        boolean ok = candidateDAO.registerCandidate(candidate);

        if (ok) {
            sendJson(ex, 200, String.format(
                "{\"message\":\"Registration successful! Welcome, %s.\",\"candidateId\":%d,\"name\":\"%s\",\"email\":\"%s\"}",
                escJson(name), candidate.getId(),
                escJson(name), escJson(email)
            ));
        } else {
            sendJson(ex, 500,
                "{\"error\":\"Registration failed. Please try again.\"}");
        }
    }

    // LOGIN

    private static void handleLogin(HttpExchange ex)
        throws IOException {

        if (!allowMethods(ex, "POST")) return;

        String body = readBody(ex);

        String email = jsonField(body, "email");
        String password = jsonField(body, "password");

        if (email.isEmpty() || password.isEmpty()) {
            sendJson(ex, 400,
                "{\"error\":\"Email and password are required.\"}");
            return;
        }

        if (!candidateDAO.isEmailRegistered(email)) {
            sendJson(ex, 404,
                "{\"error\":\"No account found for this email. Please register first.\"}");
            return;
        }

        Candidate candidate =
            candidateDAO.loginCandidate(email, password);

        if (candidate != null) {
            sendJson(ex, 200, String.format(
                "{\"message\":\"Login successful! Welcome, %s.\",\"candidateId\":%d,\"name\":\"%s\",\"email\":\"%s\"}",
                escJson(candidate.getName()),
                candidate.getId(),
                escJson(candidate.getName()),
                escJson(candidate.getEmail())
            ));
        } else {
            sendJson(ex, 401,
                "{\"error\":\"Incorrect password. Please try again.\"}");
        }
    }

    // RESUME GET AND POST

    private static void handleResume(HttpExchange ex)
        throws IOException {

        if (!allowMethods(ex, "GET", "POST")) return;

        String method = ex.getRequestMethod();

        if (method.equalsIgnoreCase("GET")) {

            String query = ex.getRequestURI().getQuery();

            int candidateId =
                queryInt(query, "candidateId", -1);

            if (candidateId == -1) {
                sendJson(ex, 400,
                    "{\"error\":\"candidateId parameter required.\"}");
                return;
            }

            Resume resume =
                resumeDAO.getResumeByCandidateId(candidateId);

            if (resume == null) {
                sendJson(ex, 404,
                    "{\"error\":\"No resume found.\"}");
                return;
            }

            sendJson(ex, 200, String.format(
                "{\"resumeName\":\"%s\",\"resumeEmail\":\"%s\",\"phone\":\"%s\",\"location\":\"%s\",\"skills\":\"%s\",\"objective\":\"%s\",\"education\":\"%s\",\"experience\":\"%s\",\"projects\":\"%s\",\"certifications\":\"%s\"}",
                escJson(resume.getResumeName()),
                escJson(resume.getResumeEmail()),
                escJson(resume.getPhone()),
                escJson(resume.getLocation()),
                escJson(resume.getSkills()),
                escJson(resume.getObjective()),
                escJson(resume.getEducation()),
                escJson(resume.getExperience()),
                escJson(resume.getProjects()),
                escJson(resume.getCertifications())
            ));

        } else if (method.equalsIgnoreCase("POST")) {

            String body = readBody(ex);

            String cid = jsonField(body, "candidateId");

            int candidateId = cid.isEmpty()
                ? 0 : Integer.parseInt(cid);

            if (candidateId == 0) {
                sendJson(ex, 400,
                    "{\"error\":\"candidateId is required.\"}");
                return;
            }

            String skills = jsonField(body, "skills");

            if (skills.isEmpty()) {
                sendJson(ex, 400,
                    "{\"error\":\"Skills field is required for matching.\"}");
                return;
            }

            Resume resume = new Resume();

            resume.setCandidateId(candidateId);
            resume.setFileName("web-resume.txt");
            resume.setFilePath("web-resume.txt");

            resume.setResumeName(jsonField(body, "resumeName"));
            resume.setResumeEmail(jsonField(body, "resumeEmail"));
            resume.setPhone(jsonField(body, "phone"));
            resume.setLocation(jsonField(body, "location"));
            resume.setSkills(skills);
            resume.setObjective(jsonField(body, "objective"));
            resume.setEducation(jsonField(body, "education"));
            resume.setExperience(jsonField(body, "experience"));
            resume.setProjects(jsonField(body, "projects"));
            resume.setCertifications(jsonField(body, "certifications"));

            boolean ok = resumeDAO.saveResume(resume);

            if (ok) {
                sendJson(ex, 200,
                    "{\"message\":\"Resume saved successfully.\"}");
            } else {
                sendJson(ex, 500,
                    "{\"error\":\"Failed to save resume.\"}");
            }
        }
    }

    // JOBS GET AND POST

    private static void handleJobs(HttpExchange ex)
        throws IOException {

        if (!allowMethods(ex, "GET", "POST")) return;

        String method = ex.getRequestMethod();

        if (method.equalsIgnoreCase("GET")) {

            ArrayList<Job> jobs = jobDAO.getAllJobs();

            StringBuilder sb = new StringBuilder("[");

            for (int i = 0; i < jobs.size(); i++) {

                Job j = jobs.get(i);

                if (i > 0) sb.append(",");

                sb.append(String.format(
                    "{\"id\":%d,\"jobTitle\":\"%s\",\"requiredSkills\":\"%s\",\"description\":\"%s\"}",
                    j.getId(),
                    escJson(j.getJobTitle()),
                    escJson(j.getRequiredSkills()),
                    escJson(j.getDescription())
                ));
            }

            sb.append("]");

            sendJson(ex, 200, sb.toString());

        } else if (method.equalsIgnoreCase("POST")) {

            String body = readBody(ex);

            String title = jsonField(body, "jobTitle");
            String skills = jsonField(body, "requiredSkills");
            String desc = jsonField(body, "description");

            if (title.isEmpty() || skills.isEmpty()) {
                sendJson(ex, 400,
                    "{\"error\":\"Job title and required skills are mandatory.\"}");
                return;
            }

            Job job = new Job(title, skills, desc);

            boolean ok = jobDAO.addJob(job);

            if (ok) {
                sendJson(ex, 200,
                    "{\"message\":\"Job posted successfully.\"}");
            } else {
                sendJson(ex, 500,
                    "{\"error\":\"Failed to post job.\"}");
            }
        }
    }

    // MATCH

    private static void handleMatch(HttpExchange ex)
        throws IOException {

        if (!allowMethods(ex, "POST")) return;

        String body = readBody(ex);

        String cidStr = jsonField(body, "candidateId");
        String jobIdStr = jsonField(body, "jobId");

        if (cidStr.isEmpty() || jobIdStr.isEmpty()) {
            sendJson(ex, 400,
                "{\"error\":\"candidateId and jobId are required.\"}");
            return;
        }

        int candidateId = Integer.parseInt(cidStr);
        int jobId = Integer.parseInt(jobIdStr);

        Resume resume =
            resumeDAO.getResumeByCandidateId(candidateId);

        if (resume == null) {
            sendJson(ex, 404,
                "{\"error\":\"No resume found. Please save your resume first.\"}");
            return;
        }

        Job job = jobDAO.getJobById(jobId);

        if (job == null) {
            sendJson(ex, 404,
                "{\"error\":\"Job not found.\"}");
            return;
        }

        String resumeSkills =
            resume.getSkills() == null ? "" : resume.getSkills();

        String jobSkills =
            job.getRequiredSkills() == null ? "" : job.getRequiredSkills();

        Set<String> candidateSet =
            Arrays.stream(resumeSkills.toLowerCase().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        List<String> requiredList =
            Arrays.stream(jobSkills.toLowerCase().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.toList());

        List<String> matched =
            requiredList.stream()
                .filter(candidateSet::contains)
                .collect(Collectors.toList());

        List<String> missing =
            requiredList.stream()
                .filter(s -> !candidateSet.contains(s))
                .collect(Collectors.toList());

        double pct = requiredList.isEmpty() ? 0.0
            : Math.round(
                (double) matched.size() /
                requiredList.size() * 10000.0
            ) / 100.0;

        String missingStr = String.join(", ", missing);

        MatchResult result =
            new MatchResult(candidateId, jobId, pct, missingStr);

        matchDAO.saveMatchResult(result);

        sendJson(ex, 200, String.format(
            "{\"matchPercentage\":%.2f,\"matchedSkills\":\"%s\",\"missingSkills\":\"%s\",\"resumeSkills\":\"%s\",\"requiredSkills\":\"%s\",\"jobTitle\":\"%s\"}",
            pct,
            escJson(String.join(", ", matched)),
            escJson(missingStr.isEmpty() ? "None" : missingStr),
            escJson(resumeSkills),
            escJson(jobSkills),
            escJson(job.getJobTitle())
        ));
    }

    // HISTORY

    private static void handleHistory(HttpExchange ex)
        throws IOException {

        if (!allowMethods(ex, "GET")) return;

        String query = ex.getRequestURI().getQuery();

        int candidateId =
            queryInt(query, "candidateId", -1);

        if (candidateId == -1) {
            sendJson(ex, 400,
                "{\"error\":\"candidateId parameter required.\"}");
            return;
        }

        ArrayList<MatchResult> results =
            matchDAO.getResultsByCandidate(candidateId);

        StringBuilder sb = new StringBuilder("[");

        for (int i = 0; i < results.size(); i++) {

            MatchResult r = results.get(i);

            Job job = jobDAO.getJobById(r.getJobId());

            String jobTitle = job != null
                ? job.getJobTitle()
                : "Job #" + r.getJobId();

            String jobSkills = job != null
                ? job.getRequiredSkills() : "";

            Resume resume =
                resumeDAO.getResumeByCandidateId(candidateId);

            String resumeSkills =
                resume != null && resume.getSkills() != null
                ? resume.getSkills() : "";

            Set<String> cSet =
                Arrays.stream(resumeSkills.toLowerCase().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());

            String matched =
                Arrays.stream(jobSkills.toLowerCase().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .filter(cSet::contains)
                    .distinct()
                    .collect(Collectors.joining(", "));

            String missing =
                r.getMissingSkills() == null ||
                r.getMissingSkills().isEmpty()
                ? "None" : r.getMissingSkills();

            if (i > 0) sb.append(",");

            sb.append(String.format(
                "{\"jobTitle\":\"%s\",\"matchPercentage\":%.2f,\"matchedSkills\":\"%s\",\"missingSkills\":\"%s\"}",
                escJson(jobTitle),
                r.getMatchPercentage(),
                escJson(matched.isEmpty() ? "None" : matched),
                escJson(missing)
            ));
        }

        sb.append("]");

        sendJson(ex, 200, sb.toString());
    }

    // CANDIDATE RANKING

    private static void handleRanking(HttpExchange ex)
        throws IOException {

        if (!allowMethods(ex, "GET")) return;

        String query = ex.getRequestURI().getQuery();

        int jobId = queryInt(query, "jobId", -1);
        int minPercentage = queryInt(query, "minPercentage", 0);
        int top = queryInt(query, "top", 0);

        if (jobId <= 0) {
            sendJson(ex, 400,
                "{\"error\":\"Valid jobId is required.\"}");
            return;
        }

        if (minPercentage < 0 || minPercentage > 100) {
            sendJson(ex, 400,
                "{\"error\":\"Percentage must be between 0 and 100.\"}");
            return;
        }

        if (top < 0) {
            sendJson(ex, 400,
                "{\"error\":\"Invalid top value.\"}");
            return;
        }

        Job job = jobDAO.getJobById(jobId);

        if (job == null) {
            sendJson(ex, 404,
                "{\"error\":\"Job not found.\"}");
            return;
        }

        ArrayList<MatchResult> results =
            matchDAO.getResultsByJob(jobId);

        ArrayList<Candidate> candidates =
            candidateDAO.getAllCandidates();

        Map<Integer, Candidate> candidateMap =
            new HashMap<>();

        for (Candidate c : candidates) {
            candidateMap.put(c.getId(), c);
        }

        StringBuilder sb = new StringBuilder("[");
        int rank = 0;

        for (MatchResult r : results) {

            if (r.getMatchPercentage() < minPercentage) {
                continue;
            }

            Candidate candidate =
                candidateMap.get(r.getCandidateId());

            if (candidate == null) {
                continue;
            }

            if (top > 0 && rank >= top) {
                break;
            }

            if (rank > 0) {
                sb.append(",");
            }

            rank++;

            sb.append(String.format(
                "{\"rank\":%d,\"candidateId\":%d,\"candidateName\":\"%s\",\"email\":\"%s\",\"matchPercentage\":%.2f,\"missingSkills\":\"%s\",\"jobTitle\":\"%s\"}",
                rank,
                candidate.getId(),
                escJson(candidate.getName()),
                escJson(candidate.getEmail()),
                r.getMatchPercentage(),
                escJson(r.getMissingSkills()),
                escJson(job.getJobTitle())
            ));
        }

        sb.append("]");

        sendJson(ex, 200, sb.toString());
    }

    // SEND JSON RESPONSE

    private static void sendJson(
        HttpExchange ex, int status, String json
    ) throws IOException {

        addCorsHeaders(ex);

        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

        ex.getResponseHeaders().set(
            "Content-Type",
            "application/json; charset=UTF-8"
        );

        ex.sendResponseHeaders(status, bytes.length);

        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    // READ REQUEST BODY

    private static String readBody(HttpExchange ex)
        throws IOException {

        try (InputStream is = ex.getRequestBody()) {
            return new String(
                is.readAllBytes(),
                StandardCharsets.UTF_8
            ).trim();
        }
    }

    // JSON FIELD EXTRACTOR

    private static String jsonField(String json, String key) {

        String search = "\"" + key + "\"";

        int idx = json.indexOf(search);

        if (idx == -1) return "";

        int colon = json.indexOf(":", idx + search.length());

        if (colon == -1) return "";

        int start = colon + 1;

        while (start < json.length() &&
               Character.isWhitespace(json.charAt(start))) {
            start++;
        }

        if (start >= json.length()) return "";

        if (json.charAt(start) == '"') {

            int end = start + 1;

            StringBuilder sb = new StringBuilder();

            while (end < json.length()) {

                char c = json.charAt(end);

                if (c == '\\' && end + 1 < json.length()) {

                    char next = json.charAt(end + 1);

                    if (next == '"') {
                        sb.append('"');
                        end += 2;
                        continue;
                    }

                    if (next == 'n') {
                        sb.append('\n');
                        end += 2;
                        continue;
                    }

                    if (next == 't') {
                        sb.append('\t');
                        end += 2;
                        continue;
                    }

                    if (next == '\\') {
                        sb.append('\\');
                        end += 2;
                        continue;
                    }
                }

                if (c == '"') break;

                sb.append(c);
                end++;
            }

            return sb.toString();

        } else {

            int end = start;

            while (end < json.length() &&
                   json.charAt(end) != ',' &&
                   json.charAt(end) != '}') {
                end++;
            }

            return json.substring(start, end).trim();
        }
    }

    // QUERY PARAMETER EXTRACTOR

    private static int queryInt(
        String query, String key, int def
    ) {

        if (query == null) return def;

        for (String part : query.split("&")) {

            String[] kv = part.split("=", 2);

            if (kv.length == 2 && kv[0].equals(key)) {

                try {
                    return Integer.parseInt(kv[1]);
                } catch (NumberFormatException e) {
                    return def;
                }
            }
        }

        return def;
    }

    // JSON ESCAPE

    private static String escJson(String s) {

        if (s == null) return "";

        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "")
                .replace("\t", "\\t");
    }
}
