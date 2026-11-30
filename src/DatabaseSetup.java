import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Initializes database schemas and verifies connectivity.
 * Creates necessary relational tables with IF NOT EXISTS to ensure
 * reliable initialization across environments.
 */
public class DatabaseSetup {

    public static void createTables() {
        Connection conn = DatabaseConnection.getConnection();

        if (conn == null) {
            System.err.println("Cannot establish database connection. Please verify:");
            System.err.println("  1. MySQL service is active.");
            System.err.println("  2. Credentials in DatabaseConnection.java match your MySQL configuration.");
            System.err.println("  3. Schema 'resume_analyzer' exists (or run database/setup.sql).");
            return;
        }

        try (Statement stmt = conn.createStatement()) {
            // 1. Users table (authentication)
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "  user_id INT AUTO_INCREMENT PRIMARY KEY," +
                "  username VARCHAR(50) NOT NULL," +
                "  password VARCHAR(255) NOT NULL," +
                "  email VARCHAR(100) UNIQUE NOT NULL," +
                "  role ENUM('admin','candidate') DEFAULT 'candidate'" +
                ")"
            );

            // Insert default administrator if not present
            stmt.executeUpdate(
                "INSERT IGNORE INTO users (user_id, username, password, email, role) " +
                "VALUES (1, 'admin', 'admin123', 'admin@example.com', 'admin')"
            );

            // 2. Candidates table (profile)
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS candidates (" +
                "  candidate_id INT AUTO_INCREMENT PRIMARY KEY," +
                "  user_id INT UNIQUE," +
                "  full_name VARCHAR(100) NOT NULL," +
                "  phone VARCHAR(50)," +
                "  location VARCHAR(100)," +
                "  total_experience VARCHAR(50)," +
                "  education VARCHAR(200)," +
                "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE" +
                ")"
            );

            // 3. Jobs table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS jobs (" +
                "  job_id INT AUTO_INCREMENT PRIMARY KEY," +
                "  job_title VARCHAR(100) NOT NULL," +
                "  company_name VARCHAR(100) DEFAULT 'TechCorp'," +
                "  description TEXT," +
                "  location VARCHAR(100) DEFAULT 'Remote'," +
                "  experience_required DECIMAL(3,1) DEFAULT 0.0," +
                "  education_required VARCHAR(100) DEFAULT 'Bachelor'," +
                "  created_by INT DEFAULT 1," +
                "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  status ENUM('active','closed') DEFAULT 'active'" +
                ")"
            );

            // 4. Resumes table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS resumes (" +
                "  resume_id INT AUTO_INCREMENT PRIMARY KEY," +
                "  candidate_id INT NOT NULL," +
                "  file_name VARCHAR(255) NOT NULL," +
                "  file_path VARCHAR(500) NOT NULL," +
                "  content TEXT," +
                "  uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id) ON DELETE CASCADE" +
                ")"
            );

            // 5. Match results table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS match_results (" +
                "  match_id INT AUTO_INCREMENT PRIMARY KEY," +
                "  candidate_id INT NOT NULL," +
                "  job_id INT NOT NULL," +
                "  matching_score DECIMAL(5,2) NOT NULL," +
                "  matched_skills INT DEFAULT 0," +
                "  total_skills INT DEFAULT 0," +
                "  missing_skills TEXT," +
                "  matched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id) ON DELETE CASCADE," +
                "  FOREIGN KEY (job_id) REFERENCES jobs(job_id) ON DELETE CASCADE" +
                ")"
            );

            System.out.println("[Database] All tables initialized and verified.");

        } catch (SQLException e) {
            System.err.println("[Database] Table verification notice: " + e.getMessage());
        }
    }
}
