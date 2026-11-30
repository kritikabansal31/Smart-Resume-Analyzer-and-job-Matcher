import java.util.ArrayList;
import java.util.Scanner;

/**
 * Main application entry point for the Smart Resume Analyzer.
 * Manages user session state, terminal navigation menus, and command routing.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    // Data Access Objects
    private static final CandidateDAO candidateDAO = new CandidateDAO();
    private static final ResumeDAO resumeDAO = new ResumeDAO();
    private static final JobDAO jobDAO = new JobDAO();
    private static final MatchResultDAO matchResultDAO = new MatchResultDAO();

    // Generic Printers (Generics & Polymorphism via Printable interface)
    private static final GenericPrinter<Candidate> candidatePrinter = new GenericPrinter<>();
    private static final GenericPrinter<Job> jobPrinter = new GenericPrinter<>();
    private static final GenericPrinter<MatchResult> resultPrinter = new GenericPrinter<>();

    // Active session candidate
    private static Candidate loggedInCandidate = null;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   SMART RESUME ANALYZER / JOB MATCHER  ");
        System.out.println("=========================================");

        // Initialize and verify database tables
        DatabaseSetup.createTables();
        System.out.println();

        boolean running = true;
        while (running) {
            showMenu();
            int choice = getIntInput("Select an option (1-13): ");

            switch (choice) {
                case 1:  registerCandidate();   break;
                case 2:  loginCandidate();      break;
                case 3:  uploadResume();        break;
                case 4:  viewResumeDetails();   break;
                case 5:  addJobRequirements();  break;
                case 6:  matchResumeWithJob();  break;
                case 7:  viewMatchingResults(); break;
                case 8:  rankCandidates();      break;
                case 9:  viewMissingSkills();   break;
                case 10: viewAllCandidates();   break;
                case 11: logout();              break;
                case 12: runThreadDemo();       break;
                case 13:
                    running = false;
                    System.out.println("Exiting Smart Resume Analyzer. Have a great day!");
                    break;
                default:
                    System.out.println("Invalid selection. Please choose a valid option between 1 and 13.");
            }
            System.out.println();
        }

        DatabaseConnection.closeConnection();
        scanner.close();
    }

    private static void showMenu() {
        System.out.println("========================================");
        System.out.println("         SMART RESUME ANALYZER          ");
        System.out.println("========================================");

        if (loggedInCandidate != null) {
            System.out.println("  Logged in as: " + loggedInCandidate.getName() + " (#" + loggedInCandidate.getId() + ")");
        } else {
            System.out.println("  Status: Guest (Not logged in)");
        }

        System.out.println("----------------------------------------");
        System.out.println("  1.  Register Candidate Profile");
        System.out.println("  2.  Candidate Login");
        System.out.println("  3.  Upload Resume (.txt file)");
        System.out.println("  4.  View Current Resume Details");
        System.out.println("  5.  Post Job Requirements");
        System.out.println("  6.  Match Resume Against Job Opening");
        System.out.println("  7.  View Candidate Matching History");
        System.out.println("  8.  Rank Applicants by Job Compatibility");
        System.out.println("  9.  Analyze Missing Skill Gaps");
        System.out.println(" 10.  List All Registered Candidates");
        System.out.println(" 11.  Logout Current Session");
        System.out.println(" 12.  Execute Multithreading Notification Demo");
        System.out.println(" 13.  Exit Application");
        System.out.println("========================================");
    }

    private static void registerCandidate() {
        System.out.println("\n--- Candidate Registration ---");

        System.out.print("Full Name : ");
        String name = scanner.nextLine().trim();

        System.out.print("Email     : ");
        String email = scanner.nextLine().trim();

        System.out.print("Password  : ");
        String password = scanner.nextLine().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            System.out.println("Validation Error: All registration fields are required.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            System.out.println("Validation Error: Please provide a valid email address.");
            return;
        }

        Candidate candidate = new Candidate(name, email, password);
        boolean success = candidateDAO.registerCandidate(candidate);

        if (success) {
            System.out.println("Registration completed successfully! You may now log in.");
        } else {
            System.out.println("Registration failed. Please try again with different credentials.");
        }
    }

    private static void loginCandidate() {
        System.out.println("\n--- Candidate Login ---");

        System.out.print("Email    : ");
        String email = scanner.nextLine().trim();

        System.out.print("Password : ");
        String password = scanner.nextLine().trim();

        Candidate candidate = candidateDAO.loginCandidate(email, password);

        if (candidate != null) {
            loggedInCandidate = candidate;
            System.out.println("Authentication successful. Welcome, " + candidate.getName() + "!");
        } else {
            System.out.println("Authentication failed. Invalid email or password.");
        }
    }

    private static void uploadResume() {
        if (!isLoggedIn()) return;

        System.out.println("\n--- Upload Resume Document ---");
        System.out.println("Enter the absolute or relative path to your resume .txt file.");
        System.out.print("Path: ");
        String filePath = scanner.nextLine().trim();

        if (filePath.isEmpty()) {
            System.out.println("File path cannot be blank.");
            return;
        }

        ResumeParser parser = new ResumeParser();
        String resumeText = parser.readFile(filePath);

        if (resumeText == null || resumeText.isEmpty()) {
            System.out.println("Failed to read file. Please ensure the target path exists and is accessible.");
            return;
        }

        System.out.println("File read successfully. Parsing resume sections...");

        String resumeName     = parser.extractName(resumeText);
        String resumeEmail    = parser.extractEmail(resumeText);
        String phone          = parser.extractPhone(resumeText);
        String location       = parser.extractLocation(resumeText);
        String objective      = parser.extractObjective(resumeText);
        String education      = parser.extractEducation(resumeText);
        String skills         = parser.extractSkills(resumeText);
        String experience     = parser.extractExperience(resumeText);
        String projects       = parser.extractProjects(resumeText);
        String certifications = parser.extractCertifications(resumeText);

        System.out.println("\n--- Extracted Resume Overview ---");
        System.out.println("Name           : " + resumeName);
        System.out.println("Email          : " + resumeEmail);
        System.out.println("Phone          : " + phone);
        System.out.println("Location       : " + location);
        System.out.println("Objective      : " + objective);
        System.out.println("Education      : " + education);
        System.out.println("Skills         : " + skills);
        System.out.println("Experience     : " + experience);
        System.out.println("Projects       : " + projects);
        System.out.println("Certifications : " + certifications);

        Resume resume = new Resume(
            loggedInCandidate.getId(), filePath, resumeText,
            resumeName, resumeEmail, phone, location,
            objective, education, skills, experience, projects, certifications
        );

        if (resumeDAO.saveResume(resume)) {
            System.out.println("\nResume persisted to database successfully.");
            sendNotification("Resume updated for candidate: " + loggedInCandidate.getName());
        } else {
            System.out.println("Failed to save resume into the database.");
        }
    }

    private static void viewResumeDetails() {
        if (!isLoggedIn()) return;

        System.out.println("\n--- Current Resume Profile ---");
        Resume resume = resumeDAO.getResumeByCandidateId(loggedInCandidate.getId());

        if (resume == null) {
            System.out.println("No resume on file for your account. Please upload one via Option 3.");
            return;
        }

        candidatePrinter.print(loggedInCandidate);
        System.out.println();
        resume.printDetails();

        System.out.println("\nRaw Text Snippet:");
        System.out.println("-----------------");
        String raw = resume.getResumeText();
        if (raw != null && !raw.isEmpty()) {
            System.out.println(raw.length() > 500 ? raw.substring(0, 500) + "\n... [truncated]" : raw);
        } else {
            System.out.println("(No raw text preview cached)");
        }
    }

    private static void addJobRequirements() {
        System.out.println("\n--- Post New Job Vacancy ---");

        System.out.print("Job Title        : ");
        String jobTitle = scanner.nextLine().trim();

        System.out.println("Required Skills (comma-separated, e.g. java, python, sql):");
        System.out.print("Skills           : ");
        String requiredSkills = scanner.nextLine().trim();

        System.out.print("Role Description : ");
        String description = scanner.nextLine().trim();

        if (jobTitle.isEmpty() || requiredSkills.isEmpty()) {
            System.out.println("Both Job Title and Required Skills are mandatory.");
            return;
        }

        Job job = new Job(jobTitle, requiredSkills, description);
        if (jobDAO.addJob(job)) {
            System.out.println("Job posting created successfully.");
        } else {
            System.out.println("Failed to create job posting.");
        }
    }

    private static void matchResumeWithJob() {
        if (!isLoggedIn()) return;

        System.out.println("\n--- Candidate-Job Matching ---");
        ArrayList<Job> jobList = jobDAO.getAllJobs();

        if (jobList.isEmpty()) {
            System.out.println("No active job postings found. Post a job via Option 5 first.");
            return;
        }

        displayJobs(jobList);

        int jobId = getIntInput("\nEnter target Job ID to evaluate: ");
        Job selectedJob = jobDAO.getJobById(jobId);

        if (selectedJob == null) {
            System.out.println("Target job not found for ID: " + jobId);
            return;
        }

        Resume resume = resumeDAO.getResumeByCandidateId(loggedInCandidate.getId());
        if (resume == null) {
            System.out.println("No resume uploaded yet. Please upload your resume first (Option 3).");
            return;
        }

        JobMatcher matcher = new JobMatcher();
        MatchResult result = matcher.calculateMatch(
            loggedInCandidate.getId(),
            selectedJob.getId(),
            resume.getSkills(),
            selectedJob.getRequiredSkills()
        );

        System.out.println("\n=== Evaluation Results ===");
        System.out.println("Evaluated Role   : " + selectedJob.getJobTitle());
        System.out.println("Candidate Skills : " + resume.getSkills());
        System.out.println("Job Requirements : " + selectedJob.getRequiredSkills());
        result.printDetails();

        matchResultDAO.saveMatchResult(result);
        System.out.println("Evaluation record stored in database.");

        sendNotification(String.format("Compatibility score of %.2f%% logged for %s",
                result.getMatchPercentage(), selectedJob.getJobTitle()));
    }

    private static void viewMatchingResults() {
        if (!isLoggedIn()) return;

        System.out.println("\n--- Candidate Match History ---");
        ArrayList<MatchResult> results = matchResultDAO.getResultsByCandidate(loggedInCandidate.getId());

        if (results.isEmpty()) {
            System.out.println("No matching evaluations recorded yet. Run a match using Option 6.");
            return;
        }

        for (MatchResult result : results) {
            Job job = jobDAO.getJobById(result.getJobId());
            String title = (job != null) ? job.getJobTitle() : "General Opening";
            System.out.println("Role: " + title);
            result.printDetails();
            System.out.println("----------------------------------------");
        }

        // Analytical Stream demonstration
        JobMatcher matcher = new JobMatcher();
        matcher.demonstrateStreamOperations(results);
    }

    private static void rankCandidates() {
        System.out.println("\n--- Applicant Ranking by Job ---");
        ArrayList<Job> jobList = jobDAO.getAllJobs();

        if (jobList.isEmpty()) {
            System.out.println("No job postings available.");
            return;
        }

        displayJobs(jobList);

        int jobId = getIntInput("\nEnter Job ID to inspect candidate leaderboard: ");
        Job selectedJob = jobDAO.getJobById(jobId);

        if (selectedJob == null) {
            System.out.println("Job ID not recognized.");
            return;
        }

        ArrayList<MatchResult> results = matchResultDAO.getResultsByJob(jobId);
        if (results.isEmpty()) {
            System.out.println("No candidates have matched against this job yet.");
            return;
        }

        System.out.println("\n=== Leaderboard for: " + selectedJob.getJobTitle() + " ===");
        int rank = 1;
        for (MatchResult r : results) {
            Candidate candidate = candidateDAO.getCandidateById(r.getCandidateId());
            String candidateName = (candidate != null) ? candidate.getName() : "Candidate #" + r.getCandidateId();

            System.out.printf("Rank #%d: %s | Match: %.2f%%\n", rank++, candidateName, r.getMatchPercentage());
            System.out.println("         Missing Skills: " + (r.getMissingSkills().isEmpty() ? "None" : r.getMissingSkills()));
        }
    }

    private static void viewMissingSkills() {
        if (!isLoggedIn()) return;

        System.out.println("\n--- Skill Gap Analysis ---");
        ArrayList<MatchResult> results = matchResultDAO.getResultsByCandidate(loggedInCandidate.getId());

        if (results.isEmpty()) {
            System.out.println("No match data available. Evaluate against a job opening first (Option 6).");
            return;
        }

        for (MatchResult r : results) {
            Job job = jobDAO.getJobById(r.getJobId());
            String title = (job != null) ? job.getJobTitle() : "Job Opening #" + r.getJobId();

            System.out.println("Position: " + title);
            System.out.printf("Current Compatibility: %.2f%%\n", r.getMatchPercentage());

            String missing = r.getMissingSkills();
            if (missing == null || missing.isEmpty()) {
                System.out.println("Skill Gap: None (Candidate meets all listed criteria).");
            } else {
                System.out.println("Recommended Skill Additions: " + missing);
            }
            System.out.println("----------------------------------------");
        }
    }

    private static void viewAllCandidates() {
        System.out.println("\n--- Registered Candidate Directory ---");
        ArrayList<Candidate> candidates = candidateDAO.getAllCandidates();
        candidatePrinter.printAll(candidates);
    }

    private static void logout() {
        if (loggedInCandidate == null) {
            System.out.println("No active session detected.");
            return;
        }
        System.out.println("Session ended for " + loggedInCandidate.getName() + ".");
        loggedInCandidate = null;
    }

    private static void runThreadDemo() {
        System.out.println("\n--- Multithreading Execution: Producer-Consumer Model ---");
        System.out.println("Starting background notification dispatcher pipeline...");

        NotificationBuffer buffer = new NotificationBuffer();
        NotificationProducer producer = new NotificationProducer(buffer, "System Notification: Candidate matches updated!");
        NotificationConsumer consumer = new NotificationConsumer(buffer);

        Thread consumerThread = new Thread(consumer);
        Thread producerThread = new Thread(producer);

        consumerThread.start();

        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        producerThread.start();

        try {
            producerThread.join();
            consumerThread.join();
        } catch (InterruptedException e) {
            System.err.println("Thread synchronization interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }

        System.out.println("Multithreading pipeline demonstration completed.");
    }

    private static void displayJobs(ArrayList<Job> jobs) {
        jobPrinter.printAll(jobs);
    }

    private static void sendNotification(String message) {
        NotificationBuffer buffer = new NotificationBuffer();
        Thread consumerThread = new Thread(new NotificationConsumer(buffer));
        Thread producerThread = new Thread(new NotificationProducer(buffer, message));

        consumerThread.start();
        producerThread.start();
    }

    private static boolean isLoggedIn() {
        if (loggedInCandidate == null) {
            System.out.println("Access Denied: Please log in first (Option 2).");
            return false;
        }
        return true;
    }

    private static int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = scanner.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Input format error: Please enter a valid integer.");
            }
        }
    }
}
