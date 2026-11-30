public class MatchResult implements Printable {

    private int id;
    private int candidateId;
    private int jobId;
    private double matchPercentage;
    private String missingSkills;

    public MatchResult() {
        this.id = 0;
        this.candidateId = 0;
        this.jobId = 0;
        this.matchPercentage = 0.0;
        this.missingSkills = "";
    }

    public MatchResult(int candidateId, int jobId, double matchPercentage, String missingSkills) {
        this.candidateId = candidateId;
        this.jobId = jobId;
        this.matchPercentage = matchPercentage;
        this.missingSkills = missingSkills;
    }

    public MatchResult(int id, int candidateId, int jobId, double matchPercentage, String missingSkills) {
        this.id = id;
        this.candidateId = candidateId;
        this.jobId = jobId;
        this.matchPercentage = matchPercentage;
        this.missingSkills = missingSkills;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(int candidateId) {
        this.candidateId = candidateId;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public double getMatchPercentage() {
        return matchPercentage;
    }

    public void setMatchPercentage(double matchPercentage) {
        this.matchPercentage = matchPercentage;
    }

    public String getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(String missingSkills) {
        this.missingSkills = missingSkills;
    }

    public void displayResult() {
        printDetails();
    }

    @Override
    public void printDetails() {
        System.out.println("Candidate ID     : " + candidateId);
        System.out.println("Job ID           : " + jobId);
        System.out.printf("Match Percentage : %.2f%%\n", matchPercentage);
        System.out.println("Missing Skills   : " + (missingSkills.isEmpty() ? "None" : missingSkills));
    }
}
