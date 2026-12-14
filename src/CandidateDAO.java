import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class CandidateDAO {

    public boolean isEmailRegistered(String email) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        String sql = "SELECT user_id FROM users WHERE email = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Email check error: " + e.getMessage());
        }
        return false;
    }

    public boolean registerCandidate(Candidate candidate) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        try {
            String checkSql = "SELECT user_id FROM users WHERE email = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, candidate.getEmail());
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Email is already registered. Please login or use another email.");
                        return false;
                    }
                }
            }

            conn.setAutoCommit(false);

            int newUserId = 0;
            String userSql = "INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, 'candidate')";
            try (PreparedStatement userStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                userStmt.setString(1, candidate.getName());
                userStmt.setString(2, candidate.getPassword());
                userStmt.setString(3, candidate.getEmail());
                userStmt.executeUpdate();

                try (ResultSet keys = userStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        newUserId = keys.getInt(1);
                    }
                }
            }

            if (newUserId == 0) {
                conn.rollback();
                conn.setAutoCommit(true);
                return false;
            }

            String candidateSql = "INSERT INTO candidates (user_id, full_name) VALUES (?, ?)";
            try (PreparedStatement candidateStmt = conn.prepareStatement(candidateSql, Statement.RETURN_GENERATED_KEYS)) {
                candidateStmt.setInt(1, newUserId);
                candidateStmt.setString(2, candidate.getName());
                candidateStmt.executeUpdate();

                try (ResultSet keys = candidateStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        candidate.setId(keys.getInt(1));
                    }
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;

        } catch (SQLException e) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException rollbackEx) {
                System.err.println("Transaction rollback failed: " + rollbackEx.getMessage());
            }
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }

    public Candidate loginCandidate(String email, String password) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return null;

        String sql = "SELECT c.candidate_id, c.full_name, u.email, u.password " +
                     "FROM users u " +
                     "JOIN candidates c ON u.user_id = c.user_id " +
                     "WHERE u.email = ? AND u.password = ? AND u.role = 'candidate'";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Candidate candidate = new Candidate();
                    candidate.setId(rs.getInt("candidate_id"));
                    candidate.setName(rs.getString("full_name"));
                    candidate.setEmail(rs.getString("email"));
                    candidate.setPassword(rs.getString("password"));
                    return candidate;
                }
            }
        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
        }
        return null;
    }

    public ArrayList<Candidate> getAllCandidates() {
        ArrayList<Candidate> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return list;

        String sql = "SELECT c.candidate_id, c.full_name, u.email " +
                     "FROM candidates c " +
                     "JOIN users u ON c.user_id = u.user_id";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Candidate c = new Candidate();
                c.setId(rs.getInt("candidate_id"));
                c.setName(rs.getString("full_name"));
                c.setEmail(rs.getString("email"));
                list.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Failed to fetch candidates: " + e.getMessage());
        }
        return list;
    }

    public Candidate getCandidateById(int candidateId) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return null;

        String sql = "SELECT c.candidate_id, c.full_name, u.email " +
                     "FROM candidates c " +
                     "JOIN users u ON c.user_id = u.user_id " +
                     "WHERE c.candidate_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, candidateId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Candidate c = new Candidate();
                    c.setId(rs.getInt("candidate_id"));
                    c.setName(rs.getString("full_name"));
                    c.setEmail(rs.getString("email"));
                    return c;
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to fetch candidate by ID: " + e.getMessage());
        }
        return null;
    }

    public boolean deleteCandidate(int candidateId) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        try {
            int userId = 0;
            String findSql = "SELECT user_id FROM candidates WHERE candidate_id = ?";
            try (PreparedStatement findStmt = conn.prepareStatement(findSql)) {
                findStmt.setInt(1, candidateId);
                try (ResultSet rs = findStmt.executeQuery()) {
                    if (rs.next()) {
                        userId = rs.getInt("user_id");
                    } else {
                        return false;
                    }
                }
            }

            conn.setAutoCommit(false);

            try (PreparedStatement delCand = conn.prepareStatement("DELETE FROM candidates WHERE candidate_id = ?")) {
                delCand.setInt(1, candidateId);
                delCand.executeUpdate();
            }

            try (PreparedStatement delUser = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
                delUser.setInt(1, userId);
                delUser.executeUpdate();
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;

        } catch (SQLException e) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException rollbackEx) {
                System.err.println("Rollback error: " + rollbackEx.getMessage());
            }
            System.err.println("Error deleting candidate: " + e.getMessage());
            return false;
        }
    }
}
