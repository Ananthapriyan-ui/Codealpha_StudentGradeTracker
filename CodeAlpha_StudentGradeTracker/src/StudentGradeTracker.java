import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class StudentGradeTracker extends JFrame {

    private List<Student> students = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTextField nameField, gradeField;
    private JLabel avgLabel, highLabel, lowLabel, totalLabel;

    // ─── Inner Data Class ───────────────────────────────────────────────
    static class Student {
        String name;
        double grade;

        Student(String name, double grade) {
            this.name = name;
            this.grade = grade;
        }

        String getLetterGrade() {
            if (grade >= 90) return "A";
            else if (grade >= 80) return "B";
            else if (grade >= 70) return "C";
            else if (grade >= 60) return "D";
            else return "F";
        }
    }

    // ─── Constructor ────────────────────────────────────────────────────
    public StudentGradeTracker() {
        setTitle("Student Grade Tracker — CodeAlpha");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Colors
        Color bg        = new Color(15, 23, 42);
        Color panel_bg  = new Color(30, 41, 59);
        Color accent    = new Color(99, 102, 241);
        Color accent2   = new Color(34, 197, 94);
        Color text      = new Color(226, 232, 240);
        Color subtext   = new Color(148, 163, 184);

        getContentPane().setBackground(bg);

        // ── Header ──────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(22, 33, 62));
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        JLabel title = new JLabel("📊  Student Grade Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(text);
        JLabel sub = new JLabel("CodeAlpha Internship — Task 1");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(subtext);
        header.add(title, BorderLayout.WEST);
        header.add(sub, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Input Panel ─────────────────────────────────────────────────
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(panel_bg);
        inputPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(accent, 1), " Add Student ",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), accent));
        inputPanel.setPreferredSize(new Dimension(250, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel nameL = styledLabel("Student Name", text);
        inputPanel.add(nameL, gbc);
        gbc.gridy = 1;
        nameField = styledTextField();
        inputPanel.add(nameField, gbc);

        gbc.gridy = 2;
        inputPanel.add(styledLabel("Grade (0–100)", text), gbc);
        gbc.gridy = 3;
        gradeField = styledTextField();
        inputPanel.add(gradeField, gbc);

        gbc.gridy = 4;
        JButton addBtn = styledButton("➕  Add Student", accent, Color.WHITE);
        addBtn.addActionListener(e -> addStudent());
        inputPanel.add(addBtn, gbc);

        gbc.gridy = 5;
        JButton removeBtn = styledButton("🗑  Remove Selected", new Color(239, 68, 68), Color.WHITE);
        removeBtn.addActionListener(e -> removeStudent());
        inputPanel.add(removeBtn, gbc);

        gbc.gridy = 6;
        JButton clearBtn = styledButton("🔄  Clear All", new Color(100, 116, 139), Color.WHITE);
        clearBtn.addActionListener(e -> clearAll());
        inputPanel.add(clearBtn, gbc);

        gbc.gridy = 7;
        JButton reportBtn = styledButton("📋  View Report", accent2, Color.WHITE);
        reportBtn.addActionListener(e -> showReport());
        inputPanel.add(reportBtn, gbc);

        // ── Stats Panel ─────────────────────────────────────────────────
        JPanel statsPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        statsPanel.setBackground(panel_bg);
        statsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(accent2, 1), " Statistics ",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), accent2));

        totalLabel = statLabel("👥  Total: 0", text);
        avgLabel   = statLabel("📈  Average: —", subtext);
        highLabel  = statLabel("🏆  Highest: —", new Color(34, 197, 94));
        lowLabel   = statLabel("📉  Lowest: —", new Color(251, 146, 60));

        statsPanel.add(totalLabel);
        statsPanel.add(avgLabel);
        statsPanel.add(highLabel);
        statsPanel.add(lowLabel);

        JPanel leftPanel = new JPanel(new BorderLayout(0, 10));
        leftPanel.setBackground(bg);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 5));
        leftPanel.add(inputPanel, BorderLayout.CENTER);
        leftPanel.add(statsPanel, BorderLayout.SOUTH);

        // ── Table ────────────────────────────────────────────────────────
        String[] cols = {"#", "Student Name", "Grade", "Letter", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setBackground(panel_bg);
        table.setForeground(text);
        table.setSelectionBackground(accent);
        table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(new Color(51, 65, 85));
        table.getTableHeader().setBackground(new Color(22, 33, 62));
        table.getTableHeader().setForeground(accent);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Center-align all cells
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < cols.length; i++) table.getColumnModel().getColumn(i).setCellRenderer(center);
        table.getColumnModel().getColumn(0).setMaxWidth(40);

        // Custom color renderer for grade column
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setHorizontalAlignment(JLabel.CENTER);
                String val = v == null ? "" : v.toString();
                if (val.equals("Pass")) {
                    setForeground(new Color(34, 197, 94));
                } else if (val.equals("Fail")) {
                    setForeground(new Color(239, 68, 68));
                } else {
                    setForeground(text);
                }
                if (!sel) setBackground(panel_bg);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(panel_bg);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(accent, 1), " Student Records ",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), accent));
        scroll.getViewport().setBackground(panel_bg);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(bg);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));
        rightPanel.add(scroll, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        // Enter key triggers add
        gradeField.addActionListener(e -> addStudent());

        // Pre-load demo data
        loadDemoData();

        setVisible(true);
    }

    // ─── Add Student ────────────────────────────────────────────────────
    private void addStudent() {
        String name = nameField.getText().trim();
        String gradeStr = gradeField.getText().trim();
        if (name.isEmpty() || gradeStr.isEmpty()) {
            showError("Please enter both name and grade.");
            return;
        }
        double grade;
        try {
            grade = Double.parseDouble(gradeStr);
        } catch (NumberFormatException e) {
            showError("Grade must be a number (e.g. 85.5)");
            return;
        }
        if (grade < 0 || grade > 100) {
            showError("Grade must be between 0 and 100.");
            return;
        }
        Student s = new Student(name, grade);
        students.add(s);
        tableModel.addRow(new Object[]{
                students.size(), s.name, String.format("%.1f", s.grade),
                s.getLetterGrade(), s.grade >= 50 ? "Pass" : "Fail"
        });
        nameField.setText(""); gradeField.setText("");
        nameField.requestFocus();
        updateStats();
    }

    // ─── Remove Selected ────────────────────────────────────────────────
    private void removeStudent() {
        // Find selected row in displayed table
        JScrollPane sp = (JScrollPane) ((JPanel) getContentPane().getComponent(1)).getComponent(0);
        JTable tbl = (JTable) sp.getViewport().getView();
        int row = tbl.getSelectedRow();
        if (row == -1) { showError("Select a student to remove."); return; }
        students.remove(row);
        tableModel.removeRow(row);
        // Re-number
        for (int i = 0; i < tableModel.getRowCount(); i++) tableModel.setValueAt(i + 1, i, 0);
        updateStats();
    }

    // ─── Clear All ──────────────────────────────────────────────────────
    private void clearAll() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Clear all student records?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            students.clear();
            tableModel.setRowCount(0);
            updateStats();
        }
    }

    // ─── Update Stats Labels ─────────────────────────────────────────────
    private void updateStats() {
        if (students.isEmpty()) {
            totalLabel.setText("👥  Total: 0");
            avgLabel.setText("📈  Average: —");
            highLabel.setText("🏆  Highest: —");
            lowLabel.setText("📉  Lowest: —");
            return;
        }
        double sum = 0, max = Double.MIN_VALUE, min = Double.MAX_VALUE;
        String topName = "", botName = "";
        for (Student s : students) {
            sum += s.grade;
            if (s.grade > max) { max = s.grade; topName = s.name; }
            if (s.grade < min) { min = s.grade; botName = s.name; }
        }
        double avg = sum / students.size();
        totalLabel.setText("👥  Total: " + students.size());
        avgLabel.setText(String.format("📈  Average: %.1f", avg));
        highLabel.setText(String.format("🏆  Highest: %.1f (%s)", max, topName));
        lowLabel.setText(String.format("📉  Lowest: %.1f (%s)", min, botName));
    }

    // ─── Show Report Dialog ──────────────────────────────────────────────
    private void showReport() {
        if (students.isEmpty()) { showError("No students to report."); return; }
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════╗\n");
        sb.append("║        STUDENT GRADE REPORT — CodeAlpha      ║\n");
        sb.append("╚══════════════════════════════════════════════╝\n\n");
        sb.append(String.format("%-4s %-20s %8s %6s %6s%n", "#", "Name", "Grade", "Letter", "Status"));
        sb.append("─".repeat(50) + "\n");
        int i = 1;
        for (Student s : students) {
            sb.append(String.format("%-4d %-20s %8.1f %6s %6s%n",
                    i++, s.name, s.grade, s.getLetterGrade(), s.grade >= 50 ? "Pass" : "Fail"));
        }
        sb.append("─".repeat(50) + "\n");
        double sum = students.stream().mapToDouble(s -> s.grade).sum();
        double max = students.stream().mapToDouble(s -> s.grade).max().orElse(0);
        double min = students.stream().mapToDouble(s -> s.grade).min().orElse(0);
        sb.append(String.format("%nTotal Students : %d", students.size()));
        sb.append(String.format("%nClass Average  : %.2f", sum / students.size()));
        sb.append(String.format("%nHighest Score  : %.1f", max));
        sb.append(String.format("%nLowest Score   : %.1f", min));
        long passed = students.stream().filter(s -> s.grade >= 50).count();
        sb.append(String.format("%nPass Rate      : %.1f%%", (passed * 100.0) / students.size()));

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setEditable(false);
        area.setBackground(new Color(15, 23, 42));
        area.setForeground(new Color(226, 232, 240));
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(480, 380));
        JOptionPane.showMessageDialog(this, sp, "Grade Report", JOptionPane.INFORMATION_MESSAGE);
    }

    // ─── Demo Data ───────────────────────────────────────────────────────
    private void loadDemoData() {
        String[][] demo = {
                {"Alice Johnson", "92"}, {"Bob Smith", "78"}, {"Carol White", "85"},
                {"David Brown", "61"}, {"Emma Davis", "95"}, {"Frank Miller", "44"}
        };
        for (String[] d : demo) {
            nameField.setText(d[0]); gradeField.setText(d[1]);
            addStudent();
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────
    private JLabel styledLabel(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setForeground(color);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private JTextField styledTextField() {
        JTextField f = new JTextField();
        f.setBackground(new Color(15, 23, 42));
        f.setForeground(new Color(226, 232, 240));
        f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(99, 102, 241), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return f;
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    private JLabel statLabel(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setForeground(color);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return l;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentGradeTracker::new);
    }
}
