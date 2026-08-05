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
    // Note: there is no visible "ID (auto)" field anymore. The internal
    // database id of whichever row is selected is tracked here instead.
    private int selectedStudentId = -1;

    private JTextField txtStudentNumber, txtFirstName, txtLastName, txtDob,
            txtEmail, txtPhone, txtCourse, txtYear, txtSearch;
    private JComboBox<String> cmbGender;

    // ---- table ----
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Studentregistrationmanagementsystem() {
        setTitle("Student Registration Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(PANEL_BG);

        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.add(buildTitlePanel(), BorderLayout.NORTH);

        JPanel registrationWrapper = new JPanel(new BorderLayout());
        registrationWrapper.setBackground(PANEL_BG);
        registrationWrapper.add(buildSectionLabel("REGISTRATION SECTION"), BorderLayout.NORTH);
        registrationWrapper.add(buildFormPanel(), BorderLayout.CENTER);
        topWrapper.add(registrationWrapper, BorderLayout.CENTER);

        add(topWrapper, BorderLayout.NORTH);

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(PANEL_BG);
        tableWrapper.add(buildSectionLabel("DISPLAY SECTION"), BorderLayout.NORTH);
        tableWrapper.add(buildTablePanel(), BorderLayout.CENTER);
        add(tableWrapper, BorderLayout.CENTER);

        add(buildButtonPanel(), BorderLayout.SOUTH);

        // Table is completely hidden until the user clicks "display"
        tableScrollPane.setVisible(false);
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

    private JPanel buildSectionLabel(String text) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(PANEL_BG);
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setForeground(HEADER_COLOR);
        panel.add(label);
        return panel;
    }

    private JPanel buildFormPanel() {
        // 3 columns x 3 rows = 9 fields, filled top-to-bottom within each
        // column (not left-to-right across rows).
        JPanel panel = new JPanel(new GridLayout(3, 3, 15, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Student Details"));
        panel.setBackground(PANEL_BG);

        txtStudentNumber = new JTextField(); // the student's own personal ID number
        txtFirstName = new JTextField();
        txtLastName = new JTextField();
        txtDob = new JTextField();
        cmbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        txtEmail = new JTextField();
        txtPhone = new JTextField();
        txtCourse = new JTextField();
        txtYear = new JTextField();

        // Column 1 (top to bottom): Student ID Number, First Name, Last Name
        // Column 2 (top to bottom): Date of Birth, Gender, Email
        // Column 3 (top to bottom): Phone Number, Course, Year of Study
        // GridLayout fills left-to-right per row, so to make it READ as
        // top-to-bottom per column, we add one item from each column per row.
        panel.add(fieldPair("Student ID Number:", txtStudentNumber));
        panel.add(fieldPair("Date of Birth (yyyy-MM-dd):", txtDob));
        panel.add(fieldPair("Phone Number:", txtPhone));

        panel.add(fieldPair("First Name:", txtFirstName));
        panel.add(fieldPair("Gender:", cmbGender));
        panel.add(fieldPair("Course:", txtCourse));

        panel.add(fieldPair("Last Name:", txtLastName));
        panel.add(fieldPair("Email:", txtEmail));
        panel.add(fieldPair("Year of Study:", txtYear));

        return panel;
    }

    /**
     * Wraps one label above one input field. The field is kept to a fixed,
     * modest width so it stays compact even though the surrounding grid
     * cell is wider.
     */
    private JPanel fieldPair(String labelText, JComponent field) {
        JPanel pair = new JPanel();
        pair.setLayout(new BoxLayout(pair, BoxLayout.Y_AXIS));
        pair.setBackground(PANEL_BG);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        Dimension fieldSize = new Dimension(210, 28);
        field.setPreferredSize(fieldSize);
        field.setMaximumSize(fieldSize);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        pair.add(label);
        pair.add(Box.createVerticalStrut(3));
        pair.add(field);
        return pair;
    }

    private JScrollPane buildTablePanel() {
        String[] columns = {"ID", "Student ID Number", "First Name", "Last Name", "DOB", "Gender",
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

        tableScrollPane = new JScrollPane(studentTable);
        return tableScrollPane;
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

        JButton btnClear = new JButton("Clear");
        styleButton(btnClear, NEUTRAL_COLOR);

        JButton btndisplay = new JButton("display");
        styleButton(btndisplay, NEUTRAL_COLOR);

        txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("Search");
        styleButton(btnSearch, UPDATE_COLOR);

        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> {
            clearForm();
            hideTable();
        });
        btndisplay.addActionListener(e -> showTableAndLoad());
        btnSearch.addActionListener(e -> searchStudents());

        panel.add(btnAdd);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);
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

        String sql = "INSERT INTO students (student_number, first_name, last_name, date_of_birth, gender, "
                + "email, phone_number, course, year_of_study) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, txtStudentNumber.getText().trim());
            pst.setString(2, txtFirstName.getText().trim());
            pst.setString(3, txtLastName.getText().trim());
            pst.setDate(4, Date.valueOf(LocalDate.parse(txtDob.getText().trim(), DATE_FORMAT)));
            pst.setString(5, cmbGender.getSelectedItem().toString());
            pst.setString(6, txtEmail.getText().trim());
            pst.setString(7, txtPhone.getText().trim());
            pst.setString(8, txtCourse.getText().trim());
            pst.setInt(9, Integer.parseInt(txtYear.getText().trim()));

            int rows = pst.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Student added successfully.");
                clearForm();
                hideTable();
            }
        } catch (SQLException ex) {
            handleSQLException(ex, "adding");
        }
    }

    private void updateStudent() {
        if (selectedStudentId == -1) {
            JOptionPane.showMessageDialog(this, "Select a student from the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm()) return;

        String sql = "UPDATE students SET student_number=?, first_name=?, last_name=?, date_of_birth=?, gender=?, "
                + "email=?, phone_number=?, course=?, year_of_study=? WHERE student_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, txtStudentNumber.getText().trim());
            pst.setString(2, txtFirstName.getText().trim());
            pst.setString(3, txtLastName.getText().trim());
            pst.setDate(4, Date.valueOf(LocalDate.parse(txtDob.getText().trim(), DATE_FORMAT)));
            pst.setString(5, cmbGender.getSelectedItem().toString());
            pst.setString(6, txtEmail.getText().trim());
            pst.setString(7, txtPhone.getText().trim());
            pst.setString(8, txtCourse.getText().trim());
            pst.setInt(9, Integer.parseInt(txtYear.getText().trim()));
            pst.setInt(10, selectedStudentId);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Student updated successfully.");
                clearForm();
                hideTable();
            }
        } catch (SQLException ex) {
            handleSQLException(ex, "updating");
        }
    }

    private void deleteStudent() {
        if (selectedStudentId == -1) {
            JOptionPane.showMessageDialog(this, "Select a student from the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this student record?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, selectedStudentId);
            int rows = pst.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully.");
                clearForm();
                hideTable();
            }
        } catch (SQLException ex) {
            handleSQLException(ex, "deleting");
        }
    }

    private void searchStudents() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            showTableAndLoad();
            return;
        }
        String sql = "SELECT * FROM students WHERE first_name LIKE ? OR last_name LIKE ? "
                + "OR email LIKE ? OR student_number LIKE ? ORDER BY student_id";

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
                tableScrollPane.setVisible(true);
                revalidate();
                repaint();
                if (!found) {
                    JOptionPane.showMessageDialog(this, "No matching students found.");
                }
            }
        } catch (SQLException ex) {
            handleSQLException(ex, "searching");
        }
    }

    private void showTableAndLoad() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM students ORDER BY student_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                addRowFromResultSet(rs);
            }
            tableScrollPane.setVisible(true);
            revalidate();
            repaint();
        } catch (SQLException ex) {
            handleSQLException(ex, "loading");
        }
    }

    private void hideTable() {
        tableModel.setRowCount(0);
        tableScrollPane.setVisible(false);
        revalidate();
        repaint();
    }

    private void addRowFromResultSet(ResultSet rs) throws SQLException {
        tableModel.addRow(new Object[]{
                rs.getInt("student_id"),
                rs.getString("student_number"),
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
        selectedStudentId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        txtStudentNumber.setText(tableModel.getValueAt(row, 1).toString());
        txtFirstName.setText(tableModel.getValueAt(row, 2).toString());
        txtLastName.setText(tableModel.getValueAt(row, 3).toString());
        txtDob.setText(tableModel.getValueAt(row, 4).toString());
        cmbGender.setSelectedItem(tableModel.getValueAt(row, 5).toString());
        txtEmail.setText(tableModel.getValueAt(row, 6).toString());
        txtPhone.setText(tableModel.getValueAt(row, 7) == null ? "" : tableModel.getValueAt(row, 7).toString());
        txtCourse.setText(tableModel.getValueAt(row, 8).toString());
        txtYear.setText(tableModel.getValueAt(row, 9).toString());
    }

    private void clearForm() {
        selectedStudentId = -1;
        txtStudentNumber.setText("");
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
        if (txtStudentNumber.getText().trim().isEmpty()) {
            warn("Student ID Number is required.");
            return false;
        }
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
            String message = ex.getMessage() != null ? ex.getMessage() : "";
            if (message.contains("student_number")) {
                JOptionPane.showMessageDialog(this, "That Student ID Number is already in use. Please use a different one.",
                        "Duplicate Student ID Number", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "A student with that email already exists.",
                        "Duplicate Entry", JOptionPane.ERROR_MESSAGE);
            }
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