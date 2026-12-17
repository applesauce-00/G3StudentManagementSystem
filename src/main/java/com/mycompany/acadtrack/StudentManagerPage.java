package com.mycompany.acadtrack;

import com.mycompany.acadtrack.databaseconnection.ConnectionString;
import com.mycompany.acadtrack.ui.UITheme;
import com.mycompany.acadtrack.ui.UITheme.ButtonVariant;
import com.mycompany.acadtrack.ui.UITheme.ModernButton;
import com.mycompany.acadtrack.ui.UITheme.RoundedPanel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class StudentManagerPage extends JFrame implements ActionListener {

    private ModernButton btnAttendance, btnStudents, btnGrades, btnSignOut;
    private ModernButton btnSearch, btnAdd, btnEdit, btnInactive;
    private JTable tblStudent;
    private JScrollPane tableScroll;
    private JTextField txtSearchName;

    private DefaultTableModel model;

    public StudentManagerPage() {
        UITheme.configureFrame(this, "AcadTrack - Faculty Portal (Student Manager)", 1024, 764, JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top Navigation Bar
        btnAttendance = new ModernButton("Attendance", ButtonVariant.NAV);
        btnStudents = new ModernButton("Students", ButtonVariant.NAV_ACTIVE);
        btnStudents.setEnabled(false);
        btnGrades = new ModernButton("Grades", ButtonVariant.NAV);
        btnSignOut = new ModernButton("Sign Out", ButtonVariant.DANGER);

        add(UITheme.createFacultyTopBar(SessionManager.subject, btnAttendance, btnStudents, btnGrades, btnSignOut),
                BorderLayout.NORTH);

        // Workspace
        JPanel workspace = new JPanel(new BorderLayout(20, 0));
        workspace.setOpaque(false);
        workspace.setBorder(new EmptyBorder(20, 24, 24, 24));

        // Left Action Sidebar
        RoundedPanel sidebar = new RoundedPanel(16, UITheme.BG_SURFACE, UITheme.BORDER);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(18, 16, 18, 16));
        sidebar.setPreferredSize(new Dimension(225, 0));

        JLabel searchSec = UITheme.createSectionLabel("FIND STUDENT");
        searchSec.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(searchSec);
        sidebar.add(Box.createVerticalStrut(8));

        txtSearchName = new JTextField();
        txtSearchName.setToolTipText("Search by last name");
        UITheme.styleTextField(txtSearchName);
        txtSearchName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtSearchName.setPreferredSize(new Dimension(190, 38));
        txtSearchName.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(txtSearchName);
        sidebar.add(Box.createVerticalStrut(8));

        btnSearch = createSidebarBtn("Search Student", ButtonVariant.PRIMARY);
        sidebar.add(btnSearch);
        sidebar.add(Box.createVerticalStrut(22));

        JLabel actionsSec = UITheme.createSectionLabel("MANAGE ROSTER");
        actionsSec.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(actionsSec);
        sidebar.add(Box.createVerticalStrut(8));

        btnAdd = createSidebarBtn("+ Add Student", ButtonVariant.SUCCESS);
        sidebar.add(btnAdd);
        sidebar.add(Box.createVerticalStrut(8));

        btnEdit = createSidebarBtn("Edit Selected", ButtonVariant.SECONDARY);
        sidebar.add(btnEdit);

        sidebar.add(Box.createVerticalGlue());

        btnInactive = createSidebarBtn("Inactive List", ButtonVariant.DANGER);
        sidebar.add(btnInactive);

        workspace.add(sidebar, BorderLayout.WEST);

        // Main Content Card
        RoundedPanel contentCard = new RoundedPanel(16, UITheme.BG_SURFACE, UITheme.BORDER);
        contentCard.setLayout(new BorderLayout(0, 14));
        contentCard.setBorder(new EmptyBorder(20, 22, 22, 22));

        JPanel cardHeader = new JPanel();
        cardHeader.setOpaque(false);
        cardHeader.setLayout(new BoxLayout(cardHeader, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel("Active Students");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.TEXT_PRIMARY);
        JLabel subheading = new JLabel("Select or double-click a student row to edit their record");
        subheading.setFont(UITheme.FONT_BODY);
        subheading.setForeground(UITheme.TEXT_SECONDARY);
        cardHeader.add(heading);
        cardHeader.add(Box.createVerticalStrut(2));
        cardHeader.add(subheading);
        contentCard.add(cardHeader, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new Object[][]{},
                new String[]{
                        "STUDENT ID",   // index 0 — hidden
                        "LAST NAME",
                        "FIRST NAME",
                        "MIDDLE NAME",
                        "SECTION",
                        "SEX",
                        "BIRTH DATE",
                        "EMAIL"
                }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblStudent = new JTable(model);
        tblStudent.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableScroll = new JScrollPane(tblStudent);
        UITheme.styleTable(tblStudent, tableScroll);

        // Hide STUDENT ID column (must be after styleTable/model set)
        tblStudent.getColumnModel().getColumn(0).setMinWidth(0);
        tblStudent.getColumnModel().getColumn(0).setMaxWidth(0);
        tblStudent.getColumnModel().getColumn(0).setWidth(0);

        // Double-click row to edit
        tblStudent.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblStudent.getSelectedRow() != -1) {
                    btnEdit.doClick();
                }
            }
        });

        contentCard.add(tableScroll, BorderLayout.CENTER);
        workspace.add(contentCard, BorderLayout.CENTER);
        add(workspace, BorderLayout.CENTER);

        loadStudents();

        UITheme.bindEnterToButton(txtSearchName, btnSearch);
        btnAdd.addActionListener(this);
        btnEdit.addActionListener(this);
        btnSearch.addActionListener(this);
        btnInactive.addActionListener(this);
        btnAttendance.addActionListener(this);
        btnGrades.addActionListener(this);
        btnSignOut.addActionListener(this);
    }

    private ModernButton createSidebarBtn(String text, ButtonVariant variant) {
        ModernButton btn = new ModernButton(text, variant);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(190, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    public void loadStudents() {
        model.setRowCount(0);
        // Only load active students
        String sql = "SELECT * FROM students WHERE is_active = 1 ORDER BY last_name ASC";

        try (Connection con = ConnectionString.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            StudentDataManager.students.clear();

            while (rs.next()) {
                String id         = rs.getString("student_id");
                String lastName   = rs.getString("last_name");
                String firstName  = rs.getString("first_name");
                String middleName = rs.getString("middle_name");
                String section    = rs.getString("section");

                String sexStr = rs.getString("sex");
                char sex = (sexStr != null && !sexStr.isEmpty()) ? sexStr.charAt(0) : 'M';

                String birthDate = rs.getString("birth_date");
                String email     = rs.getString("email");
                String password  = rs.getString("password");

                Student loadedStudent = new Student(id, lastName, firstName, middleName, section, sex, birthDate, email, password);
                StudentDataManager.addStudent(loadedStudent);

                model.addRow(new Object[]{
                        id, lastName, firstName, middleName,
                        section, String.valueOf(sex), birthDate, email
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load students: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Student findByLastName(String lastName) {
        for (Student s : StudentDataManager.students) {
            if (s.getLastName().equalsIgnoreCase(lastName)) return s;
        }
        return null;
    }

    private String getSelectedStudentId() {
        int row = tblStudent.getSelectedRow();
        return (row != -1) ? tblStudent.getValueAt(row, 0).toString() : "";
    }

    // Routes to the attendance page matching the logged-in faculty's subject
    private void navigateToAttendance() {
        switch (SessionManager.subject.toUpperCase()) {
            case "MATH":
                FrameSizeNavigation.navigate(this, new AttendanceMathPage());
                break;
            case "SCIENCE":
                FrameSizeNavigation.navigate(this, new AttendanceSciencePage());
                break;
            case "ENGLISH":
            default:
                FrameSizeNavigation.navigate(this, new AttendanceEnglishPage());
                break;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnAdd) {
            new AddStudentPage().setVisible(true);
            this.setVisible(false);
        } else if (e.getSource() == btnSearch) {
            String search = txtSearchName.getText().trim();
            if (search.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a last name to search.");
                return;
            }
            boolean found = false;
            for (int i = 0; i < model.getRowCount(); i++) {
                if (model.getValueAt(i, 1).toString().equalsIgnoreCase(search)) {
                    tblStudent.setRowSelectionInterval(i, i);
                    tblStudent.scrollRectToVisible(tblStudent.getCellRect(i, 1, true));
                    found = true;
                    break;
                }
            }
            JOptionPane.showMessageDialog(this, found ? "Student found!" : "Student not found!");
        } else if (e.getSource() == btnEdit) {
            String lastName = txtSearchName.getText().trim();
            Student s = null;

            if (!lastName.isEmpty()) {
                s = findByLastName(lastName);
            } else if (tblStudent.getSelectedRow() != -1) {
                s = StudentDataManager.findStudent(getSelectedStudentId());
            }

            if (s == null) {
                JOptionPane.showMessageDialog(this, "Please enter a last name or select a row to edit.");
                return;
            }

            // Pass is_active status - all students in this table are active (1)
            EditStudentPage esp = new EditStudentPage(
                    s.getId(), s.getLastName(), s.getFirstName(),
                    s.getMiddleName(), s.getSection(),
                    String.valueOf(s.getSex()), s.getBirthDate(),
                    s.getEmail(), 1
            );
            esp.setVisible(true);
            this.setVisible(false);
        } else if (e.getSource() == btnInactive) {
            new InactiveStudentsPage().setVisible(true);
            this.setVisible(false);
        } else if (e.getSource() == btnAttendance) {
            navigateToAttendance();
        } else if (e.getSource() == btnGrades) {
            new GradesManagerPage().setVisible(true);
            this.setVisible(false);
        } else if (e.getSource() == btnSignOut) {
            SessionManager.clear(); // clear faculty session on logout
            new LandingPageGUI().setVisible(true);
            this.setVisible(false);
        }
    }
}
