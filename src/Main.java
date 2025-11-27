import java.util.Scanner;
import java.util.InputMismatchException;

public class Main {
    public static void main(String[] args) {

        AttendanceDAO dao = new AttendanceDAO();
        Scanner sc = new Scanner(System.in);

        System.out.println("🎓 WELCOME TO STUDENT ATTENDANCE TRACKER");

        while (true) {
            System.out.println("\n-----------------------------");
            System.out.println("1. Add New Student");
            System.out.println("2. Mark Attendance");
            System.out.println("3. Check Attendance Percentage");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            try {
                // 1. We try to read a number
                int choice = sc.nextInt();
                sc.nextLine(); // Fix for Scanner bug (clears the buffer)

                switch (choice) {
                    case 1: // ADD STUDENT
                        System.out.print("Enter Roll Number: ");
                        String roll = sc.nextLine();
                        System.out.print("Enter Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Department: ");
                        String dept = sc.nextLine();

                        String email = name.toLowerCase().replaceAll(" ", "") + "@college.com";
                        Student s = new Student(roll, name, dept, email);

                        if(dao.addStudent(s)) {
                            System.out.println("✅ Student Added Successfully!");
                        }
                        break;

                    case 2: // MARK ATTENDANCE
                        System.out.print("Enter Student ID: ");
                        // We need to handle ID input error too!
                        if (!sc.hasNextInt()) {
                            System.out.println("❌ Error: ID must be a number!");
                            sc.nextLine(); // clear bad input
                            break;
                        }
                        int id = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Date (YYYY-MM-DD): ");
                        String date = sc.nextLine();

                        System.out.print("Enter Status (Present/Absent): ");
                        String status = sc.nextLine();

                        if(dao.markAttendance(id, date, status)) {
                            System.out.println("✅ Attendance Marked!");
                        }
                        break;

                    case 3: // CHECK PERCENTAGE
                        System.out.print("Enter Student ID to check: ");
                        if (!sc.hasNextInt()) {
                            System.out.println("❌ Error: ID must be a number!");
                            sc.nextLine();
                            break;
                        }
                        int checkId = sc.nextInt();
                        double pct = dao.getAttendancePercentage(checkId);

                        System.out.println("📊 Attendance: " + pct + "%");
                        if(pct < 75) {
                            System.out.println("⚠️ SHORTAGE ALERT: Student is NOT eligible.");
                        } else {
                            System.out.println("✅ Eligible for Exams.");
                        }
                        break;

                    case 4: // EXIT
                        System.out.println("Exiting... Goodbye!");
                        System.exit(0);
                        break;

                    default:
                        System.out.println("❌ Invalid Choice. Please enter 1-4.");
                }

            } catch (InputMismatchException e) {
                // 2. If user types "Aziz" instead of a number, we catch it here!
                System.out.println("❌ Error: Invalid Input! Please enter a number.");
                sc.nextLine(); // Clear the bad input (important!)
            }
        }
    }
}