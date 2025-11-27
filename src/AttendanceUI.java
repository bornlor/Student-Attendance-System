import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AttendanceUI {

    private AttendanceDAO dao;
    private JFrame frame;
    private JTextArea outputArea;
    private PieChartPanel pieChart;
    private JTable studentTable;
    private DefaultTableModel tableModel;

    // Fonts for Black Text & Medium Size
    private final Font MAIN_FONT = new Font("Arial", Font.PLAIN, 16);
    private final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 16);

    public AttendanceUI() {
        dao = new AttendanceDAO();
        initialize();
    }

    private void initialize() {
        frame = new JFrame("Student Attendance Dashboard");
        frame.setBounds(100, 100, 900, 700);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(BUTTON_FONT);

        // ================= TAB 1: ADD STUDENT =================
        JPanel addMainPanel = new JPanel(new BorderLayout());
        JPanel addFormPanel = new JPanel(new GridLayout(4, 2, 15, 25));
        addFormPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 20, 60));

        JTextField rollField = new JTextField(); rollField.setFont(MAIN_FONT);
        JTextField nameField = new JTextField(); nameField.setFont(MAIN_FONT);
        JTextField deptField = new JTextField(); deptField.setFont(MAIN_FONT);

        addFormPanel.add(createLabel("Roll Number:")); addFormPanel.add(rollField);
        addFormPanel.add(createLabel("Name:")); addFormPanel.add(nameField);
        addFormPanel.add(createLabel("Department:")); addFormPanel.add(deptField);

        JPanel addButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton addButton = new JButton("Add Student");
        addButton.setPreferredSize(new Dimension(200, 50));
        addButton.setFont(BUTTON_FONT);
        addButton.setForeground(Color.BLACK); // Black Text
        addButton.setBackground(new Color(173, 216, 230)); // Light Blue

        addButtonPanel.add(addButton);
        addButtonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        addMainPanel.add(addFormPanel, BorderLayout.NORTH);
        addMainPanel.add(addButtonPanel, BorderLayout.CENTER);

        addButton.addActionListener(e -> {
            String roll = rollField.getText();
            String name = nameField.getText();
            String dept = deptField.getText();
            String email = name.replaceAll(" ", "").toLowerCase() + "@uvce.ac.in";

            if(dao.addStudent(new Student(roll, name, dept, email))) {
                showMessage("✅ Student Added: " + name);
                rollField.setText(""); nameField.setText(""); deptField.setText("");
                loadStudentsTable();
            } else {
                showMessage("❌ Error: Could not add student.");
            }
        });

        // ================= TAB 2: MARK ATTENDANCE =================
        JPanel markMainPanel = new JPanel(new BorderLayout());
        JPanel markFormPanel = new JPanel(new GridLayout(4, 2, 15, 25));
        markFormPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 20, 60));

        JTextField markIdField = new JTextField(); markIdField.setFont(MAIN_FONT);
        // Default date set to "Today" (Simple)
        JTextField dateField = new JTextField("2024-11-27"); dateField.setFont(MAIN_FONT);

        String[] statusOptions = {"Present", "Absent"};
        JComboBox<String> statusBox = new JComboBox<>(statusOptions);
        statusBox.setFont(MAIN_FONT);

        markFormPanel.add(createLabel("Student ID:")); markFormPanel.add(markIdField);
        markFormPanel.add(createLabel("Date (YYYY-MM-DD):")); markFormPanel.add(dateField);
        markFormPanel.add(createLabel("Status:")); markFormPanel.add(statusBox);

        JPanel markButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton markButton = new JButton("Mark Attendance");
        markButton.setPreferredSize(new Dimension(200, 50));
        markButton.setFont(BUTTON_FONT);
        markButton.setForeground(Color.BLACK); // Black Text
        markButton.setBackground(new Color(144, 238, 144)); // Light Green

        markButtonPanel.add(markButton);
        markButtonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        markMainPanel.add(markFormPanel, BorderLayout.NORTH);
        markMainPanel.add(markButtonPanel, BorderLayout.CENTER);

        markButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(markIdField.getText());
                String date = dateField.getText();
                String status = (String) statusBox.getSelectedItem();

                if(dao.markAttendance(id, date, status)) {
                    showMessage("✅ Attendance Marked for ID: " + id);
                } else {
                    showMessage("❌ Failed to mark (Check ID).");
                }
            } catch (Exception ex) {
                showMessage("❌ Error: Invalid Input.");
            }
        });

        // ================= TAB 3: VISUAL CHECK =================
        JPanel checkPanel = new JPanel(new BorderLayout());
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        inputPanel.setBackground(new Color(245, 245, 245));

        JTextField checkIdField = new JTextField(10);
        checkIdField.setFont(MAIN_FONT);
        JButton checkButton = new JButton("Show Chart");
        checkButton.setFont(BUTTON_FONT);
        checkButton.setBackground(new Color(176, 196, 222));
        checkButton.setForeground(Color.BLACK);

        inputPanel.add(createLabel("Enter Student ID:"));
        inputPanel.add(checkIdField);
        inputPanel.add(checkButton);

        pieChart = new PieChartPanel();
        pieChart.setBackground(Color.WHITE);

        checkPanel.add(inputPanel, BorderLayout.NORTH);
        checkPanel.add(pieChart, BorderLayout.CENTER);

        checkButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(checkIdField.getText());
                int[] stats = dao.getAttendanceCounts(id);
                int present = stats[0];
                int total = stats[1];

                if (total == 0) {
                    showMessage("⚠️ No attendance records for ID " + id);
                    return;
                }
                double pct = (present * 100.0) / total;
                pieChart.updateStats(pct, present, total);
                showMessage("📊 ID " + id + ": " + present + "/" + total + " (" + String.format("%.1f", pct) + "%)");
            } catch (Exception ex) {
                showMessage("❌ Error: Enter a valid Number.");
            }
        });

        // ================= TAB 4: STUDENT LIST (Clean Version) =================
        JPanel listPanel = new JPanel(new BorderLayout());

        // Simple Columns - No Dates
        String[] columns = {"ID", "Roll No", "Name", "Department"};
        tableModel = new DefaultTableModel(columns, 0);
        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(30);
        studentTable.setFont(new Font("Arial", Font.PLAIN, 15));
        studentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 15));

        JScrollPane tableScroll = new JScrollPane(studentTable);
        JButton refreshButton = new JButton("Refresh List");
        refreshButton.setFont(BUTTON_FONT);
        refreshButton.addActionListener(e -> loadStudentsTable());

        listPanel.add(tableScroll, BorderLayout.CENTER);
        listPanel.add(refreshButton, BorderLayout.SOUTH);

        // Add Tabs
        tabbedPane.addTab("  Add Student  ", addMainPanel);
        tabbedPane.addTab("  Mark Attendance  ", markMainPanel);
        tabbedPane.addTab("  Visual Dashboard  ", checkPanel);
        tabbedPane.addTab("  Student List  ", listPanel);

        outputArea = new JTextArea(4, 20);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        outputArea.setBackground(new Color(30, 30, 30));
        outputArea.setForeground(Color.GREEN);
        JScrollPane scrollPane = new JScrollPane(outputArea);

        frame.add(tabbedPane, BorderLayout.CENTER);
        frame.add(scrollPane, BorderLayout.SOUTH);
        loadStudentsTable();
        frame.setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(MAIN_FONT);
        return label;
    }

    private void loadStudentsTable() {
        tableModel.setRowCount(0);
        List<Student> students = dao.getAllStudents();
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getStudentId(),
                    s.getRollNumber(),
                    s.getName(),
                    s.getDepartment()
            });
        }
    }

    private void showMessage(String msg) {
        outputArea.append(msg + "\n");
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        new AttendanceUI();
    }

    // --- PIE CHART PANEL ---
    class PieChartPanel extends JPanel {
        private double percentage = 0.0;
        private int present = 0;
        private int total = 0;

        public void updateStats(double p, int present, int total) {
            this.percentage = p;
            this.present = present;
            this.total = total;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int diameter = Math.min(width, height) - 100;
            if (diameter <= 0) return;

            int x = (width - diameter) / 2;
            int y = (height - diameter) / 2 - 20;

            g2d.setColor(new Color(230, 230, 230));
            g2d.fillOval(x, y, diameter, diameter);

            Color mainColor = (percentage < 75) ? new Color(220, 53, 69) : new Color(40, 167, 69);
            Color bgColor = (percentage < 75) ? new Color(255, 235, 238) : new Color(220, 255, 220);
            String statusText = (percentage < 75) ? "SHORTAGE" : "ELIGIBLE";
            String icon = (percentage < 75) ? "⚠️" : "✅";

            g2d.setColor(mainColor);
            int angle = (int) ((percentage / 100.0) * 360);
            g2d.fillArc(x, y, diameter, diameter, 90, -angle);

            int innerDiameter = diameter / 2;
            int innerX = x + (diameter - innerDiameter) / 2;
            int innerY = y + (diameter - innerDiameter) / 2;
            g2d.setColor(Color.WHITE);
            g2d.fillOval(innerX, innerY, innerDiameter, innerDiameter);

            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 28));
            String pctText = String.format("%.0f%%", percentage);
            FontMetrics fm = g2d.getFontMetrics();
            int pctX = innerX + (innerDiameter - fm.stringWidth(pctText)) / 2;
            int pctY = innerY + (innerDiameter + fm.getAscent()) / 2 - 15;
            g2d.drawString(pctText, pctX, pctY);

            g2d.setFont(new Font("Arial", Font.PLAIN, 16));
            g2d.setColor(Color.GRAY);
            String countText = present + " / " + total;
            fm = g2d.getFontMetrics();
            int countX = innerX + (innerDiameter - fm.stringWidth(countText)) / 2;
            int countY = pctY + 25;
            g2d.drawString(countText, countX, countY);

            g2d.setFont(new Font("Arial", Font.BOLD, 18));
            fm = g2d.getFontMetrics();
            String label = icon + " " + statusText;
            int labelW = fm.stringWidth(label) + 40;
            int labelH = 40;
            int labelX = (width - labelW) / 2;
            int labelY = y + diameter + 20;

            g2d.setColor(bgColor);
            g2d.fillRoundRect(labelX, labelY, labelW, labelH, 30, 30);
            g2d.setColor(mainColor.darker());
            g2d.drawString(label, labelX + 20, labelY + 27);
        }
    }
}