import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final CandidateDAO candidateDAO = new CandidateDAO();
    private static final ResumeDAO resumeDAO = new ResumeDAO();
    private static final JobDAO jobDAO = new JobDAO();
    private static final MatchResultDAO matchResultDAO = new MatchResultDAO();
    
    private static final NotificationLog notificationLog = new NotificationLog();

    private static final GenericPrinter<Candidate> candidatePrinter = new GenericPrinter<>();
    private static final GenericPrinter<Job> jobPrinter = new GenericPrinter<>();
    private static final GenericPrinter<MatchResult> resultPrinter = new GenericPrinter<>();

    private static Candidate loggedInCandidate = null;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   SMART RESUME ANALYZER / JOB MATCHER  ");
        System.out.println("=========================================");

        DatabaseSetup.createTables();
        System.out.println();

        boolean running = true;
        while (running) {
            showMenu();
            int choice = getIntInput("Select an option (1-11): ");

            switch (choice) {
                case 1:  registerCandidate();   break;
                case 2:  loginCandidate();      break;
                case 3:  uploadResume();        break;
                case 4:  viewResumeDetails();   break;
                case 5:  addJobRequirements();  break;
                case 6:  matchResumeWithJob();  break;
                case 7:  viewMatchingResults(); break;
                case 8:  logout();              break;
                case 9:  rankCandidates();      break;
                case 10: runThreadDemo();       break;
               case 11:
                    running = false;
                    System.out.println("Exiting Smart Resume Analyzer. Have a great day!");
                     break;
                default:
                    System.out.println("Invalid selection. Please choose a valid option between 1 and 11.");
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
        System.out.println("  8.  Logout Current Session");
        System.out.println("  9.  Rank Applicants by Job Compatibility");
        System.out.println(" 10.  Notification Manager");
        System.out.println(" 11.  Exit Application");
        System.out.println("========================================");
    }

    private static void registerCandidate() {
        System.out.println("\n--- Candidate Registration ---");

        String name = "";
        while (true) {
            System.out.print("Full Name : ");
            name = scanner.nextLine().trim();
            if (!name.isEmpty()) {
                break;
            }
            System.out.println("Validation Error: Full name cannot be empty. Please enter your name.");
        }

        System.out.println("\nEmail Format:");
        System.out.println("  - Example: name123@gmail.com");
        System.out.println("  - Email must contain @");
        System.out.println("  - Email must contain a valid domain and extension.");
        String email = "";
        while (true) {
            System.out.print("Email     : ");
            email = scanner.nextLine().trim();
            if (email.isEmpty()) {
                System.out.println("Validation Error: Email cannot be empty. Please enter your email.");
                continue;
            }
            if (!email.contains("@") || !email.contains(".")) {
                System.out.println("Validation Error: Invalid email format. Please enter a valid email address.");
                continue;
            }
            if (candidateDAO.isEmailRegistered(email)) {
                System.out.println("Validation Error: This email is already registered. Please use a different email.");
                continue;
            }
            break;
        }

        System.out.println("\nPassword Requirements:");
        System.out.println("  - Minimum 5 characters.");
        System.out.println("  - At least 1 uppercase letter (A-Z).");
        System.out.println("  - At least 1 number (0-9).");
        System.out.println("  - At least 1 special character (@, #, $, !).");
        String password = "";
        while (true) {
            System.out.print("Password  : ");
            password = scanner.nextLine().trim();
            if (password.isEmpty()) {
                System.out.println("Validation Error: Password cannot be empty. Please enter a password.");
                continue;
            }
            if (password.length() < 5) {
                System.out.println("Validation Error: Password must be at least 5 characters long.");
                continue;
            }
            if (!password.chars().anyMatch(Character::isUpperCase)) {
                System.out.println("Validation Error: Password must contain at least 1 uppercase letter.");
                continue;
            }
            if (!password.chars().anyMatch(Character::isDigit)) {
                System.out.println("Validation Error: Password must contain at least 1 number.");
                continue;
            }
            if (!password.chars().anyMatch(c -> !Character.isLetterOrDigit(c))) {
                System.out.println("Validation Error: Password must contain at least 1 special character.");
                continue;
            }
            break;
        }

        Candidate candidate = new Candidate(name, email, password);
        boolean success = candidateDAO.registerCandidate(candidate);

        if (success) {
            System.out.println("Registration completed successfully! Welcome, " + name + ". You may now log in.");
        } else {
            System.out.println("Registration failed. Please try again.");
        }
    }

    private static void loginCandidate() {
        System.out.println("\n--- Candidate Login ---");

        String email = "";
        while (true) {
            System.out.print("Email    : ");
            email = scanner.nextLine().trim();
            if (email.isEmpty()) {
                System.out.println("Validation Error: Email cannot be empty. Please enter your email.");
                continue;
            }
            if (!email.contains("@") || !email.contains(".")) {
                System.out.println("Invalid email format. Please enter a valid email address.");
                continue;
            }
            if (!candidateDAO.isEmailRegistered(email)) {
                System.out.println("No account found for this email.");
                System.out.println("Please register yourself first.");
                System.out.println("\n  1. Register New Account");
                System.out.println("  2. Try Another Email");
                System.out.println("  3. Back to Main Menu");
                int subChoice = getIntInput("Select an option (1-3): ");
                if (subChoice == 1) {
                    registerCandidate();
                    return;
                } else if (subChoice == 3) {
                    return;
                }
                continue;
            }
            break;
        }

        while (true) {
            System.out.print("Password : ");
            String password = scanner.nextLine().trim();

            Candidate candidate = candidateDAO.loginCandidate(email, password);

            if (candidate != null) {
                loggedInCandidate = candidate;
                System.out.println("Authentication successful. Welcome, " + candidate.getName() + "!");
                return;
            }

            System.out.println("Authentication failed. Invalid password.");
            System.out.println("Please enter the correct password.");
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

        System.out.println("\n--- Match Resume Against Job Opening ---");
        ArrayList<Job> jobList = jobDAO.getAllJobs();

        if (jobList.isEmpty()) {
            System.out.println("No active job postings found. Post a job via Option 5 first.");
            return;
        }

        System.out.println("\nAvailable Jobs:");
        for (Job job : jobList) {
            System.out.println("  [" + job.getId() + "] " + job.getJobTitle());
        }

        int jobId = getIntInput("\nEnter Job ID to match with: ");
        Job selectedJob = jobDAO.getJobById(jobId);

        if (selectedJob == null) {
            System.out.println("Job ID not found. Please enter a valid Job ID from the list.");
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

        String matchedSkills = deriveMatchedSkills(resume.getSkills(), selectedJob.getRequiredSkills());
        String missingSkills = (result.getMissingSkills() != null && !result.getMissingSkills().isEmpty())
                               ? result.getMissingSkills() : "None";

        System.out.println("\n--- Match Result ---");
        System.out.println("Job Title        : " + selectedJob.getJobTitle());
        System.out.println("Your Skills      : " + resume.getSkills());
        System.out.println("Required Skills  : " + selectedJob.getRequiredSkills());
        System.out.printf( "Match Percentage : %.0f%%\n", result.getMatchPercentage());
        System.out.println("Missing Skills   : " + missingSkills);

        matchResultDAO.saveMatchResult(result);
        System.out.println("\nResult Saved.");

        sendNotification(String.format("Match completed: %.0f%% for %s by %s",
                result.getMatchPercentage(), selectedJob.getJobTitle(), loggedInCandidate.getName()));

        ArrayList<MatchResult> allResults = matchResultDAO.getResultsByJob(selectedJob.getId());
        if (!allResults.isEmpty()) {
            System.out.println("\n--- Rankings for: " + selectedJob.getJobTitle() + " ---");
            int rank = 1;
            for (MatchResult r : allResults) {
                Candidate c = candidateDAO.getCandidateById(r.getCandidateId());
                String candidateName = (c != null) ? c.getName() : "Candidate #" + r.getCandidateId();

                Resume cResume = resumeDAO.getResumeByCandidateId(r.getCandidateId());
                String cResumeSkills = (cResume != null && cResume.getSkills() != null) ? cResume.getSkills() : "";
                String cMatched = deriveMatchedSkills(cResumeSkills, selectedJob.getRequiredSkills());
                String cMissing = (r.getMissingSkills() != null && !r.getMissingSkills().isEmpty())
                                  ? r.getMissingSkills() : "None";

                System.out.println("\nRank #" + rank++ + ":");
                System.out.println("Candidate Name : " + candidateName);
                System.out.printf( "Match          : %.0f%%\n", r.getMatchPercentage());
                System.out.println("Matched Skills : " + (cMatched.isEmpty() ? "None" : cMatched));
                System.out.println("Missing Skills : " + cMissing);
            }
        }
    }

    private static void viewMatchingResults() {
        if (!isLoggedIn()) return;

        System.out.println("\n--- Candidate Matching History ---");
        ArrayList<MatchResult> results = matchResultDAO.getResultsByCandidate(loggedInCandidate.getId());

        if (results.isEmpty()) {
            System.out.println("No matching evaluations recorded yet. Run a match using Option 6.");
            return;
        }

        Resume resume = resumeDAO.getResumeByCandidateId(loggedInCandidate.getId());
        String resumeSkills = (resume != null && resume.getSkills() != null) ? resume.getSkills() : "";

        for (MatchResult result : results) {
            Job job = jobDAO.getJobById(result.getJobId());
            String jobTitle       = (job != null) ? job.getJobTitle()       : "General Opening";
            String requiredSkills = (job != null) ? job.getRequiredSkills() : "";

            String matchedSkills = deriveMatchedSkills(resumeSkills, requiredSkills);
            String missingSkills = (result.getMissingSkills() != null && !result.getMissingSkills().isEmpty())
                                   ? result.getMissingSkills() : "None";

            System.out.println("\nCandidate Name   : " + loggedInCandidate.getName());
            System.out.println("Job Title        : " + jobTitle);
            System.out.printf( "Match Percentage : %.0f%%\n", result.getMatchPercentage());
            System.out.println("Matched Skills   : " + (matchedSkills.isEmpty() ? "None" : matchedSkills));
            System.out.println("Missing Skills   : " + missingSkills);
            System.out.println("-----------------------------------");
        }
    }

    private static void viewMissingSkills() {
        if (!isLoggedIn()) return;

        System.out.println("\n--- Analyze Missing Skill Gaps ---");
        ArrayList<MatchResult> results = matchResultDAO.getResultsByCandidate(loggedInCandidate.getId());

        if (results.isEmpty()) {
            System.out.println("No match data available. Run a match using Option 6 first.");
            return;
        }

        for (MatchResult r : results) {
            Job job = jobDAO.getJobById(r.getJobId());
            String title   = (job != null) ? job.getJobTitle() : "Job Opening #" + r.getJobId();
            String missing = (r.getMissingSkills() != null && !r.getMissingSkills().isEmpty())
                             ? r.getMissingSkills() : "None";

            System.out.println("\nJob Title        : " + title);
            System.out.printf( "Match Percentage : %.0f%%\n", r.getMatchPercentage());
            System.out.println("Missing Skills   : " + missing);
            System.out.println("-----------------------------------");
        }
    }

    private static void rankCandidates() {
        System.out.println("\n--- Rank Applicants by Job Compatibility ---");
        ArrayList<Job> jobList = jobDAO.getAllJobs();

        if (jobList.isEmpty()) {
            System.out.println("No job postings available. Post a job via Option 5 first.");
            return;
        }

        System.out.println("\nAvailable Jobs:");
        for (Job job : jobList) {
            System.out.println("  [" + job.getId() + "] " + job.getJobTitle());
        }

        int jobId = getIntInput("\nEnter Job ID to see rankings: ");
        Job selectedJob = jobDAO.getJobById(jobId);

        if (selectedJob == null) {
            System.out.println("Job ID not found. Please enter a valid Job ID from the list.");
            return;
        }

        ArrayList<MatchResult> results = matchResultDAO.getResultsByJob(selectedJob.getId());

        if (results.isEmpty()) {
            System.out.println("No candidates have matched against this job yet.");
            System.out.println("Ask candidates to run a match via Option 6 first.");
            return;
        }

        System.out.println("\n--- Rankings for: " + selectedJob.getJobTitle() + " ---");
        int rank = 1;
        for (MatchResult r : results) {
            Candidate c = candidateDAO.getCandidateById(r.getCandidateId());
            String candidateName = (c != null) ? c.getName() : "Candidate #" + r.getCandidateId();
            String missing = (r.getMissingSkills() != null && !r.getMissingSkills().isEmpty())
                             ? r.getMissingSkills() : "None";

            System.out.println("\nRank #" + rank++ + " : " + candidateName);
            System.out.printf( "Match          : %.0f%%\n", r.getMatchPercentage());
            System.out.println("Missing Skills : " + missing);
        }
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
        System.out.println("\n--- Notification Manager ---");

        java.util.List<NotificationLog.Entry> all       = notificationLog.getAll();
        java.util.List<NotificationLog.Entry> pending   = notificationLog.getPending();
        java.util.List<NotificationLog.Entry> delivered = notificationLog.getDelivered();

        System.out.println("Total notifications  : " + all.size());
        System.out.println("Pending              : " + pending.size());
        System.out.println("Delivered            : " + delivered.size());

        if (all.isEmpty()) {
            System.out.println("\nNo notifications recorded yet.");
            System.out.println("Notifications are generated automatically when you:");
            System.out.println("  - Upload or update a resume        (Option 3)");
            System.out.println("  - Run a resume-job match           (Option 6)");
            return;
        }

        if (!delivered.isEmpty()) {
            System.out.println("\n[ Delivered Notifications ]");
            int index = 1;
            for (NotificationLog.Entry e : delivered) {
                System.out.println("  " + index++ + ". [DELIVERED] " + e.getMessage());
            }
        }

        if (!pending.isEmpty()) {
            System.out.println("\n[ Pending Notifications — Processing now via Producer-Consumer pipeline ]");
            for (NotificationLog.Entry entry : pending) {
                System.out.println("  Queuing: " + entry.getMessage());

                NotificationBuffer buffer    = new NotificationBuffer();
                Thread consumerThread        = new Thread(new NotificationConsumer(buffer));
                Thread producerThread        = new Thread(new NotificationProducer(buffer, entry.getMessage()));

                consumerThread.start();
                producerThread.start();

                try {
                    producerThread.join();
                    consumerThread.join();
                } catch (InterruptedException e) {
                    System.err.println("Thread interrupted: " + e.getMessage());
                    Thread.currentThread().interrupt();
                }

                entry.markDelivered();
            }
            System.out.println("\nAll pending notifications have been processed and delivered.");
        } else {
            System.out.println("\nNo pending notifications. All events have been delivered.");
        }
    }

   

    private static void displayJobs(ArrayList<Job> jobs) {
        jobPrinter.printAll(jobs);
    }

    private static void sendNotification(String message) {
        notificationLog.addEntry(message);

        NotificationBuffer buffer = new NotificationBuffer();
        NotificationConsumer consumer = new NotificationConsumer(buffer);
        NotificationProducer producer = new NotificationProducer(buffer, message);

        Thread consumerThread = new Thread(consumer);
        Thread producerThread = new Thread(producer);

        consumerThread.start();
        producerThread.start();

        new Thread(() -> {
            try {
                producerThread.join();
                consumerThread.join();
                java.util.List<NotificationLog.Entry> pending = notificationLog.getPending();
                for (int i = pending.size() - 1; i >= 0; i--) {
                    NotificationLog.Entry entry = pending.get(i);
                    if (entry.getMessage().equals(message)) {
                        entry.markDelivered();
                        break;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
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
    private static String deriveMatchedSkills(String resumeSkills, String requiredSkills) {

    if (resumeSkills == null) resumeSkills = "";
    if (requiredSkills == null) requiredSkills = "";

    java.util.Set<String> candidateSkills = new java.util.HashSet<>();

    for (String skill : resumeSkills.toLowerCase().split(",")) {
        candidateSkills.add(skill.trim());
    }

    java.util.List<String> matched = new java.util.ArrayList<>();

    for (String skill : requiredSkills.toLowerCase().split(",")) {
        String s = skill.trim();

        if (!s.isEmpty() && candidateSkills.contains(s) && !matched.contains(s)) {
            matched.add(s);
        }
    }

    return String.join(", ", matched);
}
}
