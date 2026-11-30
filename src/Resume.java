public class Resume implements Printable {

    private int id;
    private int candidateId;
    private String fileName;
    private String filePath;

    private String resumeName;
    private String resumeEmail;
    private String phone;
    private String location;
    private String objective;
    private String education;
    private String skills;
    private String experience;
    private String projects;
    private String certifications;

    private String resumeText;

    public Resume() {
        this.id             = 0;
        this.candidateId    = 0;
        this.fileName       = "";
        this.filePath       = "";
        this.resumeName     = "";
        this.resumeEmail    = "";
        this.phone          = "";
        this.location       = "";
        this.objective      = "";
        this.education      = "";
        this.skills         = "";
        this.experience     = "";
        this.projects       = "";
        this.certifications = "";
        this.resumeText     = "";
    }

    public Resume(int candidateId, String filePath, String resumeText,
                  String resumeName, String resumeEmail, String phone,
                  String location, String objective, String education,
                  String skills, String experience, String projects,
                  String certifications) {

        this.candidateId    = candidateId;
        this.filePath       = filePath;
        this.fileName       = extractFileName(filePath);
        this.resumeText     = resumeText;
        this.resumeName     = resumeName;
        this.resumeEmail    = resumeEmail;
        this.phone          = phone;
        this.location       = location;
        this.objective      = objective;
        this.education      = education;
        this.skills         = skills;
        this.experience     = experience;
        this.projects       = projects;
        this.certifications = certifications;
    }

    private String extractFileName(String path) {
        if (path == null || path.isEmpty()) {
            return "resume.txt";
        }
        int lastBackslash = path.lastIndexOf("\\");
        int lastSlash     = path.lastIndexOf("/");
        int lastSeparator = Math.max(lastBackslash, lastSlash);

        if (lastSeparator >= 0 && lastSeparator < path.length() - 1) {
            return path.substring(lastSeparator + 1);
        }
        return path;
    }

    public void displayResume() {
        printDetails();
    }

    @Override
    public void printDetails() {
        System.out.println("--- Resume Details ---");
        System.out.println("File Name      : " + fileName);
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
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCandidateId() { return candidateId; }
    public void setCandidateId(int candidateId) { this.candidateId = candidateId; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getResumeText() { return resumeText; }
    public void setResumeText(String resumeText) { this.resumeText = resumeText; }

    public String getResumeName() { return resumeName; }
    public void setResumeName(String resumeName) { this.resumeName = resumeName; }

    public String getResumeEmail() { return resumeEmail; }
    public void setResumeEmail(String resumeEmail) { this.resumeEmail = resumeEmail; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getObjective() { return objective; }
    public void setObjective(String objective) { this.objective = objective; }

    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    public String getProjects() { return projects; }
    public void setProjects(String projects) { this.projects = projects; }

    public String getCertifications() { return certifications; }
    public void setCertifications(String certs) { this.certifications = certs; }
}
