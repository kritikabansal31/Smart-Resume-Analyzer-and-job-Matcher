import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Data Access Object for candidate-job matching metrics.
 * Persists match score percentages and skill gap breakdowns.
 */
public class MatchResultDAO {

    public boolean saveMatchResult(MatchResult result) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        try {
            boolean exists = false;
            int existingId = 0;

            String checkSql = "SELECT match_id FROM match_results WHERE candidate_id = ? AND job_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, result.getCandidateId());
                checkStmt.setInt(2, result.getJobId());
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        exists = true;
                        existingId = rs.getInt("match_id");
                    }
                }
            }

            if (exists) {
                String updateSql = "UPDATE match_results SET matching_score = ?, missing_skills = ? WHERE match_id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setDouble(1, result.getMatchPercentage());
                    updateStmt.setString(2, result.getMissingSkills());
                    updateStmt.setInt(3, existingId);
                    return updateStmt.executeUpdate() > 0;
                }
            } else {
                String insertSql = "INSERT INTO match_results (candidate_id, job_id, matching_score, matched_skills, total_skills, missing_skills) " +
                                  "VALUES (?, ?, ?, 0, 0, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setInt(1, result.getCandidateId());
                    insertStmt.setInt(2, result.getJobId());
                    insertStmt.setDouble(3, result.getMatchPercentage());
                    insertStmt.setString(4, result.getMissingSkills());
                    return insertStmt.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving match analytics: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<MatchResult> getResultsByJob(int jobId) {
        ArrayList<MatchResult> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return list;

        String sql = "SELECT match_id, candidate_id, job_id, matching_score, missing_skills " +
                     "FROM match_results WHERE job_id = ? ORDER BY matching_score DESC";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, jobId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    MatchResult r = new MatchResult();
                    r.setId(rs.getInt("match_id"));
                    r.setCandidateId(rs.getInt("candidate_id"));
                    r.setJobId(rs.getInt("job_id"));
                    r.setMatchPercentage(rs.getDouble("matching_score"));
                    r.setMissingSkills(rs.getString("missing_skills"));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching results by job: " + e.getMessage());
        }
        return list;
    }

    public ArrayList<MatchResult> getResultsByCandidate(int candidateId) {
        ArrayList<MatchResult> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return list;

        String sql = "SELECT match_id, candidate_id, job_id, matching_score, missing_skills " +
                     "FROM match_results WHERE candidate_id = ? ORDER BY matching_score DESC";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, candidateId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    MatchResult r = new MatchResult();
                    r.setId(rs.getInt("match_id"));
                    r.setCandidateId(rs.getInt("candidate_id"));
                    r.setJobId(rs.getInt("job_id"));
                    r.setMatchPercentage(rs.getDouble("matching_score"));
                    r.setMissingSkills(rs.getString("missing_skills"));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching results by candidate: " + e.getMessage());
        }
        return list;
    }
}
