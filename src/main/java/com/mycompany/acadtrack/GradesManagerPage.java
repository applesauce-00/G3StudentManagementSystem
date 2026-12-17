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
import javax.swing.table.*;

public class GradesManagerPage extends JFrame implements ActionListener {

    private ModernButton btnAttendance, btnStudents, btnGrades, btnSignOut;
    private ModernButton btnSearch, btnEdit;
    private JTable tblGrades;
    private JScrollPane tableScroll;
    private JTextField txtSearchName;

    private DefaultTableModel model;

    public GradesManagerPage() {
        UITheme.configureFrame(this, "AcadTrack - Faculty Portal (Grades Manager)", 1024, 764, JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top Navigation Bar
        btnAttendance = new ModernButton("Attendance", ButtonVariant.NAV);
        btnStudents = new ModernButton("Students", ButtonVariant.NAV);
        btnGrades = new ModernButton("Grades", ButtonVariant.NAV_ACTIVE);
        btnGrades.setEnabled(false);
        btnSignOut = new ModernButton("Sign Out", ButtonVariant.DANGER);

        add(UITheme.createFacultyTopBar(SessionManager.subject, btnAttendance, btnStudents, btnGrades, btnSignOut),
                BorderLayout.NORTH);

        // Workspace
        JPanel workspace = new JPanel(new BorderLayout(20, 0));
        workspace.setOpaque(false);
        workspace.setBorder(new EmptyBorder(20, 24, 24, 24));

        // Left Sidebar
        RoundedPanel sidebar = new RoundedPanel(16, UITheme.BG_SURFACE, UITheme.BORDER);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(18, 16, 18, 16));
        sidebar.setPreferredSize(new Dimension(235, 0));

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

        JLabel actionsSec = UITheme.createSectionLabel("GRADE ACTIONS");
        actionsSec.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(actionsSec);
        sidebar.add(Box.createVerticalStrut(8));

        btnEdit = createSidebarBtn("Edit Grades", ButtonVariant.SUCCESS);
        sidebar.add(btnEdit);
        sidebar.add(Box.createVerticalGlue());

        workspace.add(sidebar, BorderLayout.WEST);

        // Main Content Card
        RoundedPanel contentCard = new RoundedPanel(16, UITheme.BG_SURFACE, UITheme.BORDER);
        contentCard.setLayout(new BorderLayout(0, 14));
        contentCard.setBorder(new EmptyBorder(20, 22, 22, 22));

        JPanel cardHeader = new JPanel();
        cardHeader.setOpaque(false);
        cardHeader.setLayout(new BoxLayout(cardHeader, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel("Student Grades Overview");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.TEXT_PRIMARY);
        JLabel subheading = new JLabel("Select or double-click a student row to encode grades for " + SessionManager.subject);
        subheading.setFont(UITheme.FONT_BODY);
        subheading.setForeground(UITheme.TEXT_SECONDARY);
        cardHeader.add(heading);
        cardHeader.add(Box.createVerticalStrut(2));
        cardHeader.add(subheading);
        contentCard.add(cardHeader, BorderLayout.NORTH);

        // STUDENT ID at index 0 is hidden - keeps ID available for DB lookup
        String[] columns = {
            "STUDENT ID",   // index 0 — hidden
            "NAME",         // index 1
            "SECTION",      // index 2
            "MATH",         // index 3
            "SCIENCE",      // index 4
            "ENGLISH",      // index 5
            "GWA",          // index 6
            "GRADE STATUS"  // index 7
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tblGrades = new JTable(model);
        tblGrades.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblGrades.setRowSelectionAllowed(true);
        tableScroll = new JScrollPane(tblGrades);
        UITheme.styleTable(tblGrades, tableScroll);

        // Hide STUDENT ID column visually — still readable via getValueAt(row, 0)
        tblGrades.getColumnModel().getColumn(0).setMinWidth(0);
        tblGrades.getColumnModel().getColumn(0).setMaxWidth(0);
        tblGrades.getColumnModel().getColumn(0).setWidth(0);

        tblGrades.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblGrades.getSelectedRow() != -1) {
                    btnEdit.doClick();
                }
            }
        });

        contentCard.add(tableScroll, BorderLayout.CENTER);
        workspace.add(contentCard, BorderLayout.CENTER);
        add(workspace, BorderLayout.CENTER);

        UITheme.bindEnterToButton(txtSearchName, btnSearch);
        btnAttendance.addActionListener(this);
        btnStudents.addActionListener(this);
        btnSearch.addActionListener(this);
        btnEdit.addActionListener(this);
        btnSignOut.addActionListener(this);

        loadGradesFromDatabase();
    }

    private ModernButton createSidebarBtn(String text, ButtonVariant variant) {
        ModernButton btn = new ModernButton(text, variant);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(190, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    public void loadGradesFromDatabase() {
        String sql = "SELECT s.student_id, "
                + "       CONCAT(s.last_name, ', ', s.first_name) AS full_name, "
                + "       s.section, "
                + "       COALESCE(g.math_grade, 0.0) AS math_grade, "
                + "       COALESCE(g.science_grade, 0.0) AS science_grade, "
                + "       COALESCE(g.english_grade, 0.0) AS english_grade, "
                + "       COALESCE(g.gwa, 0.0) AS gwa, "
                + "       COALESCE(g.grade_status, 'PENDING') AS grade_status "
                + "FROM students s "
                + "LEFT JOIN student_grades g ON s.student_id = g.student_id "
                + "WHERE s.is_active = 1 "
                + "ORDER BY s.last_name ASC";

        try (Connection con = ConnectionString.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("student_id"),                        // index 0 — hidden
                    rs.getString("full_name"),                         // index 1
                    rs.getString("section"),                           // index 2
                    String.format("%.2f", rs.getDouble("math_grade")), // index 3
                    String.format("%.2f", rs.getDouble("science_grade")), // index 4
                    String.format("%.2f", rs.getDouble("english_grade")), // index 5
                    String.format("%.2f", rs.getDouble("gwa")),        // index 6
                    rs.getString("grade_status")                       // index 7
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading records from database: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnEdit) {
            int selectedRow = tblGrades.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a student row first!");
                return;
            }

            GradesEditorPage gep = new GradesEditorPage(this, selectedRow, model);
            gep.setVisible(true);
            setVisible(false);
        } else if (e.getSource() == btnSearch) {
            String search = txtSearchName.getText().trim();

            if (search.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a last name to search.");
                return;
            }

            boolean found = false;

            for (int i = 0; i < model.getRowCount(); i++) {
                // Column 1 is NAME formatted as "LastName, FirstName"
                String fullName = model.getValueAt(i, 1).toString();
                String lastName = fullName.split(",")[0].trim();

                if (lastName.equalsIgnoreCase(search)) {
                    tblGrades.setRowSelectionInterval(i, i);
                    tblGrades.scrollRectToVisible(tblGrades.getCellRect(i, 1, true));
                    found = true;
                    break;
                }
            }

            if (found) {
                JOptionPane.showMessageDialog(this, "Student found!");
            } else {
                JOptionPane.showMessageDialog(this, "Student not found!");
            }
        } else if (e.getSource() == btnStudents) {
            new StudentManagerPage().setVisible(true);
            dispose();
        } else if (e.getSource() == btnAttendance) {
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
        } else if (e.getSource() == btnSignOut) {
            SessionManager.clear();
            new LandingPageGUI().setVisible(true);
            dispose();
        }
    }
}
