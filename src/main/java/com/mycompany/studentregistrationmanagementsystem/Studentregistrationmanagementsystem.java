/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.studentregistrationmanagementsystem;

/**
 *
 * @author Home
 */


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public class Studentregistrationmanagementsystem extends JFrame {

    // ---- color palette ----
    private static final Color HEADER_COLOR = new Color(25, 55, 95);
    private static final Color PANEL_BG = new Color(240, 244, 248);
    private static final Color ADD_COLOR = new Color(46, 139, 87);
    private static final Color UPDATE_COLOR = new Color(52, 106, 168);
    private static final Color DELETE_COLOR = new Color(178, 58, 58);
    private static final Color NEUTRAL_COLOR = new Color(90, 98, 110);

    // ---- form fields ----
    private JTextField txtStudentID, txtFirstName, txtLastName, txtDob,
            txtEmail, txtPhone, txtCourse, txtYear, txtSearch;
    private JComboBox<String> cmbGender;

    // ---- table ----
    private JTable studentTable;
    private DefaultTableModel tableModel;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Studentregistrationmanagementsystem() {
        setTitle("Student Registration Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(PANEL_BG);

        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.add(buildTitlePanel(), BorderLayout.NORTH);
        topWrapper.add(buildFormPanel(), BorderLayout.CENTER);

        add(topWrapper, BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        loadAllStudents();
    }

    // ==================== UI BUILDING ====================

    private JPanel buildTitlePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(HEADER_COLOR);
        panel.setPreferredSize(new Dimension(0, 50));
        JLabel title = new JLabel("Student Registration Management System");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        panel.add(title);
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 6, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Student Details"));
        panel.setBackground(PANEL_BG);

        txtStudentID = new JTextField();
        txtStudentID.setEditable(false);
        txtStudentID.setEnabled(false);
        txtFirstName = new JTextField();
        txtLastName = new JTextField();
        txtDob = new JTextField();
        cmbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        txtEmail = new JTextField();
        txtPhone = new JTextField();
        txtCourse = new JTextField();
        txtYear = new JTextField();

        panel.add(new JLabel("Student ID:"));
        panel.add(txtStudentID);
        panel.add(new JLabel("First Name:"));
        panel.add(txtFirstName);
        panel.add(new JLabel("Last Name:"));
        panel.add(txtLastName);

        panel.add(new JLabel("Date of Birth (yyyy-MM-dd):"));
        panel.add(txtDob);
        panel.add(new JLabel("Gender:"));
        panel.add(cmbGender);
        panel.add(new JLabel("Email:"));
        panel.add(txtEmail);

        panel.add(new JLabel("Phone Number:"));
        panel.add(txtPhone);
        panel.add(new JLabel("Course:"));
        panel.add(txtCourse);
        panel.add(new JLabel("Year of Study:"));
        panel.add(txtYear);

        return panel;
    }

    private JScrollPane buildTablePanel() {
        String[] columns = {"ID", "First Name", "Last Name", "DOB", "Gender",
                "Email", "Phone", "Course", "Year", "Enrolled"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && studentTable.getSelectedRow() != -1) {
                populateFormFromSelectedRow();
            }
        });

        studentTable.getTableHeader().setBackground(HEADER_COLOR);
        studentTable.getTableHeader().setForeground(Color.WHITE);
        studentTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        studentTable.setRowHeight(24);
        studentTable.setSelectionBackground(new Color(180, 210, 240));
        studentTable.setGridColor(new Color(220, 220, 220));

        return new JScrollPane(studentTable);
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBackground(PANEL_BG);

        JButton btnAdd = new JButton("Add");
        styleButton(btnAdd, ADD_COLOR);

        JButton btnUpdate = new JButton("Update");
        styleButton(btnUpdate, UPDATE_COLOR);

        JButton btnDelete = new JButton("Delete");
        styleButton(btnDelete, DELETE_COLOR);

        JButton btndisplay = new JButton("display");
        styleButton(btndisplay, NEUTRAL_COLOR);

        txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("Search");
        styleButton(btnSearch, UPDATE_COLOR);

        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());

        btndisplay.addActionListener(e -> loadAllStudents());
        btnSearch.addActionListener(e -> searchStudents());

        panel.add(btnAdd);
        panel.add(btnUpdate);
        panel.add(btnDelete);

        panel.add(btndisplay);
        JLabel searchLabel = new JLabel("   Search:");
        panel.add(searchLabel);
        panel.add(txtSearch);
        panel.add(btnSearch);

        return panel;
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
    }

    // ==================== CRUD ====================

    private void addStudent() {
        if (!validateForm()) return;

        String sql = "INSERT INTO students (first_name, last_name, date_of_birth, gender, "
                + "email, phone_number, course, year_of_study) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, txtFirstName.getText().trim());
            pst.setString(2, txtLastName.getText().trim());
            pst.setDate(3, Date.valueOf(LocalDate.parse(txtDob.getText().trim(), DATE_FORMAT)));
            pst.setString(4, cmbGender.getSelectedItem().toString());
            pst.setString(5, txtEmail.getText().trim());
            pst.setString(6, txtPhone.getText().trim());
            pst.setString(7, txtCourse.getText().trim());
            pst.setInt(8, Integer.parseInt(txtYear.getText().trim()));

            int rows = pst.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Student added successfully.");
                clearForm();
                loadAllStudents();
            }
        } catch (SQLException ex) {
            handleSQLException(ex, "adding");
        }
    }

    private void updateStudent() {
        if (txtStudentID.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Select a student from the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm()) return;

        String sql = "UPDATE students SET first_name=?, last_name=?, date_of_birth=?, gender=?, "
                + "email=?, phone_number=?, course=?, year_of_study=? WHERE student_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, txtFirstName.getText().trim());
            pst.setString(2, txtLastName.getText().trim());
            pst.setDate(3, Date.valueOf(LocalDate.parse(txtDob.getText().trim(), DATE_FORMAT)));
            pst.setString(4, cmbGender.getSelectedItem().toString());
            pst.setString(5, txtEmail.getText().trim());
            pst.setString(6, txtPhone.getText().trim());
            pst.setString(7, txtCourse.getText().trim());
            pst.setInt(8, Integer.parseInt(txtYear.getText().trim()));
            pst.setInt(9, Integer.parseInt(txtStudentID.getText().trim()));

            int rows = pst.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Student updated successfully.");
                clearForm();
                loadAllStudents();
            }
        } catch (SQLException ex) {
            handleSQLException(ex, "updating");
        }
    }

    private void deleteStudent() {
        if (txtStudentID.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Select a student from the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this student record?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, Integer.parseInt(txtStudentID.getText().trim()));
            int rows = pst.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully.");
                clearForm();
                loadAllStudents();
            }
        } catch (SQLException ex) {
            handleSQLException(ex, "deleting");
        }
    }

    private void searchStudents() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadAllStudents();
            return;
        }
        String sql = "SELECT * FROM students WHERE first_name LIKE ? OR last_name LIKE ? "
                + "OR email LIKE ? OR CAST(student_id AS CHAR) LIKE ? ORDER BY student_id";

        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            String like = "%" + keyword + "%";
            pst.setString(1, like);
            pst.setString(2, like);
            pst.setString(3, like);
            pst.setString(4, like);

            try (ResultSet rs = pst.executeQuery()) {
                boolean found = false;
                while (rs.next()) {
                    addRowFromResultSet(rs);
                    found = true;
                }
                if (!found) {
                    JOptionPane.showMessageDialog(this, "No matching students found.");
                }
            }
        } catch (SQLException ex) {
            handleSQLException(ex, "searching");
        }
    }

    private void loadAllStudents() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM students ORDER BY student_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                addRowFromResultSet(rs);
            }
        } catch (SQLException ex) {
            handleSQLException(ex, "loading");
        }
    }

    private void addRowFromResultSet(ResultSet rs) throws SQLException {
        tableModel.addRow(new Object[]{
                rs.getInt("student_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getDate("date_of_birth"),
                rs.getString("gender"),
                rs.getString("email"),
                rs.getString("phone_number"),
                rs.getString("course"),
                rs.getInt("year_of_study"),
                rs.getDate("enrollment_date")
        });
    }

    // ==================== HELPERS ====================

    private void populateFormFromSelectedRow() {
        int row = studentTable.getSelectedRow();
        txtStudentID.setText(tableModel.getValueAt(row, 0).toString());
        txtFirstName.setText(tableModel.getValueAt(row, 1).toString());
        txtLastName.setText(tableModel.getValueAt(row, 2).toString());
        txtDob.setText(tableModel.getValueAt(row, 3).toString());
        cmbGender.setSelectedItem(tableModel.getValueAt(row, 4).toString());
        txtEmail.setText(tableModel.getValueAt(row, 5).toString());
        txtPhone.setText(tableModel.getValueAt(row, 6) == null ? "" : tableModel.getValueAt(row, 6).toString());
        txtCourse.setText(tableModel.getValueAt(row, 7).toString());
        txtYear.setText(tableModel.getValueAt(row, 8).toString());
    }

    private void clearForm() {
        txtStudentID.setText("");
        txtFirstName.setText("");
        txtLastName.setText("");
        txtDob.setText("");
        cmbGender.setSelectedIndex(0);
        txtEmail.setText("");
        txtPhone.setText("");
        txtCourse.setText("");
        txtYear.setText("");
        studentTable.clearSelection();
    }

    private boolean validateForm() {
        if (txtFirstName.getText().trim().isEmpty() || txtLastName.getText().trim().isEmpty()) {
            warn("First name and last name are required.");
            return false;
        }
        if (txtDob.getText().trim().isEmpty()) {
            warn("Date of birth is required.");
            return false;
        }
        try {
            LocalDate.parse(txtDob.getText().trim(), DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            warn("Date of birth must be in yyyy-MM-dd format, e.g. 2003-05-21.");
            return false;
        }
        if (txtEmail.getText().trim().isEmpty() || !EMAIL_PATTERN.matcher(txtEmail.getText().trim()).matches()) {
            warn("Please enter a valid email address.");
            return false;
        }
        if (txtCourse.getText().trim().isEmpty()) {
            warn("Course is required.");
            return false;
        }
        if (txtYear.getText().trim().isEmpty()) {
            warn("Year of study is required.");
            return false;
        }
        try {
            int year = Integer.parseInt(txtYear.getText().trim());
            if (year < 1 || year > 6) {
                warn("Year of study must be between 1 and 6.");
                return false;
            }
        } catch (NumberFormatException ex) {
            warn("Year of study must be a whole number.");
            return false;
        }
        return true;
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private void handleSQLException(SQLException ex, String action) {
        if (ex.getErrorCode() == 1062) {
            JOptionPane.showMessageDialog(this, "A student with that email already exists.",
                    "Duplicate Entry", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Database error while " + action + " student:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== MAIN ====================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Studentregistrationmanagementsystem app = new Studentregistrationmanagementsystem();
            app.setVisible(true);
        });
    }
}