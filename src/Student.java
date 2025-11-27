public class Student {

    // 1. Private Fields (Encapsulation)
    private int studentId;
    private String rollNumber;
    private String name;
    private String department;
    private String email;

    // 2. Constructor (To create a new Student object easily)
    public Student(String rollNumber, String name, String department, String email) {
        this.rollNumber = rollNumber;
        this.name = name;
        this.department = department;
        this.email = email;
    }

    // Empty constructor (sometimes needed for database tools)
    public Student() {}

    // 3. Getters and Setters
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    // 4. toString Method (Print nicely)
    @Override
    public String toString() {
        return "ID: " + studentId + " | Roll: " + rollNumber + " | Name: " + name + " | Dept: " + department;
    }
}
