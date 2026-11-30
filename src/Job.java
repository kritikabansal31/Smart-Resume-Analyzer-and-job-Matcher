public class Job implements Printable {

    private int id;
    private String jobTitle;
    private String requiredSkills;
    private String description;

    public Job() {
        this.id = 0;
        this.jobTitle = "";
        this.requiredSkills = "";
        this.description = "";
    }

    public Job(String jobTitle, String requiredSkills, String description) {
        this.jobTitle = jobTitle;
        this.requiredSkills = requiredSkills;
        this.description = description;
    }

    public Job(int id, String jobTitle, String requiredSkills, String description) {
        this.id = id;
        this.jobTitle = jobTitle;
        this.requiredSkills = requiredSkills;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void displayJob() {
        printDetails();
    }

    @Override
    public void printDetails() {
        System.out.println("Job ID          : " + id);
        System.out.println("Title           : " + jobTitle);
        System.out.println("Required Skills : " + requiredSkills);
        System.out.println("Description     : " + description);
    }
}
