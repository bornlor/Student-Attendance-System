import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AttendanceDAO {

    // FEATURE 1: Add a new student to the database
    public boolean addStudent(Student student) {
        String query = "INSERT INTO students (roll_number, name, department, email) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(query)) {

            pstmt.setString(1, student.getRollNumber());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getDepartment());
            pstmt.setString(4, student.getEmail());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("❌ Error adding student: " + e.getMessage());
            return false;
        }
    }

    // FEATURE 2: Mark attendance for a specific student
    public boolean markAttendance(int studentId, String date, String status) {
        String query = "INSERT INTO attendance (student_id, attendance_date, status) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(query)) {

            pstmt.setInt(1, studentId);
            pstmt.setDate(2, java.sql.Date.valueOf(date)); // Converts "YYYY-MM-DD" to SQL Date
            pstmt.setString(3, status);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("❌ Error marking attendance: " + e.getMessage());
            return false;
        }
    }
    // FEATURE 3: Calculate Attendance Percentage
    // This is the "Business Logic" interviewers look for.
    public double getAttendancePercentage(int studentId) {
        String query = "SELECT status FROM attendance WHERE student_id = ?";

        int totalDays = 0;
        int presentDays = 0;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(query)) {

            pstmt.setInt(1, studentId);
            java.sql.ResultSet rs = pstmt.executeQuery();

            // Loop through all attendance records for this student
            while (rs.next()) {
                totalDays++;
                if ("Present".equalsIgnoreCase(rs.getString("status"))) {
                    presentDays++;
                }
            }

            if (totalDays == 0) return 0.0; // Avoid division by zero error

            return (presentDays * 100.0) / totalDays;

        } catch (SQLException e) {
            System.out.println("❌ Error calculating percentage: " + e.getMessage());
            return 0.0;
        }
    }
    // FEATURE 4: Get Raw Counts (Present vs Total)
    // Returns an array: [PresentCount, TotalCount]
    public int[] getAttendanceCounts(int studentId) {
        String query = "SELECT status FROM attendance WHERE student_id = ?";
        int total = 0;
        int present = 0;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(query)) {

            pstmt.setInt(1, studentId);
            java.sql.ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                total++;
                if ("Present".equalsIgnoreCase(rs.getString("status"))) {
                    present++;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new int[]{present, total}; // Example: returns [15, 20]
    }
    // FEATURE 5: Get All Students for the List View
    public java.util.List<Student> getAllStudents() {
        java.util.List<Student> list = new java.util.ArrayList<>();
        String query = "SELECT * FROM students";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(query);
             java.sql.ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Student s = new Student();
                s.setStudentId(rs.getInt("student_id"));
                s.setRollNumber(rs.getString("roll_number"));
                s.setName(rs.getString("name"));
                s.setDepartment(rs.getString("department"));
                s.setEmail(rs.getString("email"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    // FEATURE 6: Get the very first date attendance was ever taken
    public String getGlobalStartDate() {
        String query = "SELECT MIN(attendance_date) FROM attendance";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(query);
             java.sql.ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                String date = rs.getString(1);
                return (date == null) ? "No Classes Yet" : date;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "N/A";
    }
}

