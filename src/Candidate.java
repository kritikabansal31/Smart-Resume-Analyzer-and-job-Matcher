public class Candidate extends Person {

    private String password;

    public Candidate() {
        super();
        this.password = "";
    }

    public Candidate(String name, String email, String password) {
        super(name, email);
        this.password = password;
    }

    public Candidate(int id, String name, String email, String password) {
        super(id, name, email);
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void displayInfo() {
        printDetails();
    }

    @Override
    public void printDetails() {
        System.out.println("Candidate ID : " + id);
        System.out.println("Name         : " + name);
        System.out.println("Email        : " + email);
    }
}
