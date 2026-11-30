import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object (DAO) for persisting and retrieving candidate resumes.
 * Uses PreparedStatement to prevent SQL injection.
 */
public class ResumeDAO {

    public boolean saveResume(Resume resume) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        String content = "NAME: "           + resume.getResumeName()     + "\n"
                       + "EMAIL: "          + resume.getResumeEmail()    + "\n"
                       + "PHONE: "          + resume.getPhone()          + "\n"
                       + "LOCATION: "       + resume.getLocation()       + "\n"
                       + "OBJECTIVE: "      + resume.getObjective()      + "\n"
                       + "EDUCATION: "      + resume.getEducation()      + "\n"
                       + "SKILLS: "         + resume.getSkills()         + "\n"
                       + "EXPERIENCE: "     + resume.getExperience()     + "\n"
                       + "PROJECTS: "       + resume.getProjects()       + "\n"
                       + "CERTIFICATIONS: " + resume.getCertifications();

        try {
            boolean exists = false;
            try (PreparedStatement checkStmt = conn.prepareStatement(
                    "SELECT resume_id FROM resumes WHERE candidate_id = ?")) {
                checkStmt.setInt(1, resume.getCandidateId());
                try (ResultSet rs = checkStmt.executeQuery()) {
                    exists = rs.next();
                }
            }

            if (exists) {
                String updateSql = "UPDATE resumes SET file_name = ?, file_path = ?, content = ? WHERE candidate_id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setString(1, resume.getFileName());
                    updateStmt.setString(2, resume.getFilePath());
                    updateStmt.setString(3, content);
                    updateStmt.setInt(4, resume.getCandidateId());
                    return updateStmt.executeUpdate() > 0;
                }
            } else {
                String insertSql = "INSERT INTO resumes (candidate_id, file_name, file_path, content) VALUES (?, ?, ?, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setInt(1, resume.getCandidateId());
                    insertStmt.setString(2, resume.getFileName());
                    insertStmt.setString(3, resume.getFilePath());
                    insertStmt.setString(4, content);
                    return insertStmt.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error saving resume: " + e.getMessage());
            return false;
        }
    }

    public Resume getResumeByCandidateId(int candidateId) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return null;

        String query = "SELECT resume_id, candidate_id, file_name, file_path, content FROM resumes WHERE candidate_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, candidateId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Resume resume = new Resume();
                    resume.setId(rs.getInt("resume_id"));
                    resume.setCandidateId(rs.getInt("candidate_id"));
                    resume.setFileName(rs.getString("file_name"));
                    resume.setFilePath(rs.getString("file_path"));

                    parseContent(resume, rs.getString("content"));
                    return resume;
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error fetching resume: " + e.getMessage());
        }
        return null;
    }

    private void parseContent(Resume resume, String content) {
        if (content == null || content.isEmpty()) return;

        for (String line : content.split("\n")) {
            if (line.startsWith("NAME: ")) {
                resume.setResumeName(line.substring(6).trim());
            } else if (line.startsWith("EMAIL: ")) {
                resume.setResumeEmail(line.substring(7).trim());
            } else if (line.startsWith("PHONE: ")) {
                resume.setPhone(line.substring(7).trim());
            } else if (line.startsWith("LOCATION: ")) {
                resume.setLocation(line.substring(10).trim());
            } else if (line.startsWith("OBJECTIVE: ")) {
                resume.setObjective(line.substring(11).trim());
            } else if (line.startsWith("EDUCATION: ")) {
                resume.setEducation(line.substring(11).trim());
            } else if (line.startsWith("SKILLS: ")) {
                resume.setSkills(line.substring(8).trim());
            } else if (line.startsWith("EXPERIENCE: ")) {
                resume.setExperience(line.substring(12).trim());
            } else if (line.startsWith("PROJECTS: ")) {
                resume.setProjects(line.substring(10).trim());
            } else if (line.startsWith("CERTIFICATIONS: ")) {
                resume.setCertifications(line.substring(16).trim());
            }
        }
    }
}
