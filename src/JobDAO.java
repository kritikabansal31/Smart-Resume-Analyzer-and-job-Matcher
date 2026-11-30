import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Data Access Object for Job vacancies.
 * Handles persistence, queries, and unpacking of job criteria.
 */
public class JobDAO {

    public boolean addJob(Job job) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        String packedDescription = "SKILLS:" + job.getRequiredSkills() + "\nDESC:" + job.getDescription();
        String sql = "INSERT INTO jobs (job_title, description, created_by, status) VALUES (?, ?, ?, 'active')";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, job.getJobTitle());
            stmt.setString(2, packedDescription);
            stmt.setInt(3, 1); // Default creator/admin id

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error saving job profile: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<Job> getAllJobs() {
        ArrayList<Job> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return list;

        String sql = "SELECT job_id, job_title, description FROM jobs WHERE status = 'active'";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Job job = new Job();
                job.setId(rs.getInt("job_id"));
                job.setJobTitle(rs.getString("job_title"));
                unpackDescription(job, rs.getString("description"));
                list.add(job);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving jobs: " + e.getMessage());
        }
        return list;
    }

    public Job getJobById(int jobId) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return null;

        String sql = "SELECT job_id, job_title, description FROM jobs WHERE job_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, jobId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Job job = new Job();
                    job.setId(rs.getInt("job_id"));
                    job.setJobTitle(rs.getString("job_title"));
                    unpackDescription(job, rs.getString("description"));
                    return job;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving job by ID: " + e.getMessage());
        }
        return null;
    }

    public boolean deleteJob(int jobId) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;

        String sql = "DELETE FROM jobs WHERE job_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, jobId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting job: " + e.getMessage());
            return false;
        }
    }

    private void unpackDescription(Job job, String packed) {
        if (packed == null || packed.isEmpty()) {
            job.setRequiredSkills("");
            job.setDescription("");
            return;
        }

        if (packed.startsWith("SKILLS:") && packed.contains("\nDESC:")) {
            int descIndex = packed.indexOf("\nDESC:");
            String skillsPart = packed.substring(7, descIndex).trim();
            String descPart = packed.substring(descIndex + 6).trim();
            job.setRequiredSkills(skillsPart);
            job.setDescription(descPart);
        } else {
            job.setRequiredSkills("");
            job.setDescription(packed);
        }
    }
}
