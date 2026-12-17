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

public class StudentLandingPage extends JFrame implements ActionListener {

    private JLabel lblSectionTitle, lblSectionDesc;
    private ModernButton btnSignOut, btnProfile, btnGrades, btnSubjects, btnReportCard, btnAttendance;
    private JPanel ProfilePanel, GradesPanel, SubjectsPanel, ReportCardPanel, AttendancePanel;

    // Table Models for Dynamic DB Updates
    private DefaultTableModel profileModel;
    private DefaultTableModel gradesModel;
    private DefaultTableModel subjectsModel;
    private DefaultTableModel reportCardModel;
    private DefaultTableModel attendanceModel;

    // Tracker variable for the active user
    private String loggedInStudentId;

    // Constructor accepts the validated login ID
    public StudentLandingPage(String studentId) {
        this.loggedInStudentId = studentId;

        UITheme.configureFrame(this, "AcadTrack - Student Portal", 1024, 764, JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top Bar
        btnSignOut = new ModernButton("Sign Out", ButtonVariant.DANGER);
        btnSignOut.addActionListener(this);
        JPanel topBar = UITheme.createTopBar("Student Portal", "ID: " + studentId, null, btnSignOut);
        add(topBar, BorderLayout.NORTH);

        // Main Workspace
        JPanel workspace = new JPanel(new BorderLayout(20, 0));
        workspace.setOpaque(false);
        workspace.setBorder(new EmptyBorder(20, 24, 24, 24));

        // Left Sidebar Navigation
        RoundedPanel sidebar = new RoundedPanel(16, UITheme.BG_SURFACE, UITheme.BORDER);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(18, 14, 18, 14));
        sidebar.setPreferredSize(new Dimension(210, 0));

        JLabel menuHeader = UITheme.createSectionLabel("STUDENT MENU");
        menuHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuHeader.setBorder(new EmptyBorder(0, 6, 10, 0));
        sidebar.add(menuHeader);

        btnProfile = createSidebarButton("Profile", ButtonVariant.SIDEBAR_ACTIVE);
        btnGrades = createSidebarButton("Grades", ButtonVariant.SIDEBAR);
        btnSubjects = createSidebarButton("Subjects", ButtonVariant.SIDEBAR);
        btnReportCard = createSidebarButton("Report Card", ButtonVariant.SIDEBAR);
        btnAttendance = createSidebarButton("Attendance", ButtonVariant.SIDEBAR);

        sidebar.add(btnProfile);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnGrades);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnSubjects);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnReportCard);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnAttendance);
        sidebar.add(Box.createVerticalGlue());

        workspace.add(sidebar, BorderLayout.WEST);

        // Main Content Card
        RoundedPanel contentCard = new RoundedPanel(16, UITheme.BG_SURFACE, UITheme.BORDER);
        contentCard.setLayout(new BorderLayout(0, 14));
        contentCard.setBorder(new EmptyBorder(20, 22, 22, 22));

        JPanel contentHeader = new JPanel();
        contentHeader.setOpaque(false);
        contentHeader.setLayout(new BoxLayout(contentHeader, BoxLayout.Y_AXIS));
        lblSectionTitle = new JLabel("Student Profile");
        lblSectionTitle.setFont(UITheme.FONT_TITLE);
        lblSectionTitle.setForeground(UITheme.TEXT_PRIMARY);
        lblSectionDesc = new JLabel("Personal details and enrollment information");
        lblSectionDesc.setFont(UITheme.FONT_BODY);
        lblSectionDesc.setForeground(UITheme.TEXT_SECONDARY);
        contentHeader.add(lblSectionTitle);
        contentHeader.add(Box.createVerticalStrut(2));
        contentHeader.add(lblSectionDesc);
        contentCard.add(contentHeader, BorderLayout.NORTH);

        JPanel panelStack = new JPanel();
        panelStack.setOpaque(false);
        panelStack.setLayout(new OverlayLayout(panelStack));

        // PROFILE PANEL
        ProfilePanel = new JPanel(new BorderLayout());
        ProfilePanel.setOpaque(false);
        String[] profileColumns = {"STUDENT INFO", "DETAILS"};
        profileModel = createReadOnlyModel(profileColumns);
        JTable profileTable = new JTable(profileModel);
        JScrollPane profileScroll = new JScrollPane(profileTable);
        UITheme.styleTable(profileTable, profileScroll);
        ProfilePanel.add(profileScroll, BorderLayout.CENTER);
        ProfilePanel.setVisible(true);
        panelStack.add(ProfilePanel);

        // GRADES PANEL
        GradesPanel = new JPanel(new BorderLayout());
        GradesPanel.setOpaque(false);
        String[] gradeColumns = {"SUBJECT", "FINAL GRADE", "STATUS"};
        gradesModel = createReadOnlyModel(gradeColumns);
        JTable gradesTable = new JTable(gradesModel);
        JScrollPane gradesScroll = new JScrollPane(gradesTable);
        UITheme.styleTable(gradesTable, gradesScroll);
        GradesPanel.add(gradesScroll, BorderLayout.CENTER);
        GradesPanel.setVisible(false);
        panelStack.add(GradesPanel);

        // SUBJECT PANEL
        SubjectsPanel = new JPanel(new BorderLayout());
        SubjectsPanel.setOpaque(false);
        String[] subjColumns = {"SUBJECT", "INSTRUCTOR", "SCHEDULE"};
        subjectsModel = createReadOnlyModel(subjColumns);
        JTable subjectsTable = new JTable(subjectsModel);
        JScrollPane subjectsScroll = new JScrollPane(subjectsTable);
        UITheme.styleTable(subjectsTable, subjectsScroll);
        SubjectsPanel.add(subjectsScroll, BorderLayout.CENTER);
        SubjectsPanel.setVisible(false);
        panelStack.add(SubjectsPanel);

        // REPORT CARD PANEL
        ReportCardPanel = new JPanel(new BorderLayout());
        ReportCardPanel.setOpaque(false);
        String[] reportColumns = {"YEAR", "AVERAGE", "STATUS", "HONORS"};
        reportCardModel = createReadOnlyModel(reportColumns);
        JTable reportTable = new JTable(reportCardModel);
        JScrollPane reportScroll = new JScrollPane(reportTable);
        UITheme.styleTable(reportTable, reportScroll);
        ReportCardPanel.add(reportScroll, BorderLayout.CENTER);
        ReportCardPanel.setVisible(false);
        panelStack.add(ReportCardPanel);

        // ATTENDANCE PANEL
        AttendancePanel = new JPanel(new BorderLayout());
        AttendancePanel.setOpaque(false);
        String[] attColumns = {"SUBJECT", "WEEK 1", "WEEK 2", "WEEK 3", "WEEK 4", "WEEK 5",
                               "WEEK 6", "WEEK 7", "WEEK 8", "WEEK 9", "WEEK 10"};
        attendanceModel = createReadOnlyModel(attColumns);
        JTable attendanceTable = new JTable(attendanceModel);
        attendanceTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane attScroll = new JScrollPane(attendanceTable);
        UITheme.styleTable(attendanceTable, attScroll);
        attendanceTable.getColumnModel().getColumn(0).setPreferredWidth(110);
        for (int i = 1; i < attendanceTable.getColumnCount(); i++) {
            attendanceTable.getColumnModel().getColumn(i).setPreferredWidth(80);
        }
        AttendancePanel.add(attScroll, BorderLayout.CENTER);
        AttendancePanel.setVisible(false);
        panelStack.add(AttendancePanel);

        contentCard.add(panelStack, BorderLayout.CENTER);
        workspace.add(contentCard, BorderLayout.CENTER);
        add(workspace, BorderLayout.CENTER);

        // Run dynamic database queries immediately
        refreshStudentData();
    }

    private ModernButton createSidebarButton(String label, ButtonVariant variant) {
        ModernButton btn = new ModernButton(label, variant);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(180, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(this);
        return btn;
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    private void setActiveTab(ModernButton active, String title, String desc) {
        btnProfile.setVariant(ButtonVariant.SIDEBAR);
        btnGrades.setVariant(ButtonVariant.SIDEBAR);
        btnSubjects.setVariant(ButtonVariant.SIDEBAR);
        btnReportCard.setVariant(ButtonVariant.SIDEBAR);
        btnAttendance.setVariant(ButtonVariant.SIDEBAR);
        active.setVariant(ButtonVariant.SIDEBAR_ACTIVE);
        lblSectionTitle.setText(title);
        lblSectionDesc.setText(desc);
    }

    // Reload
    private void refreshStudentData() {
        loadLiveProfile();
        loadLiveGradesAndData();
    }

    // Getting details dynamically directly from the database table matching the login ID
    private void loadLiveProfile() {
        profileModel.setRowCount(0);

        String sql = "SELECT * FROM students WHERE student_id = ?";

        System.out.println("DEBUG: Querying profile for ID: " + loggedInStudentId);

        try (Connection con = ConnectionString.getConnection()) {
            if (con == null) {
                System.out.println("ERROR: Database connection failed.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, loggedInStudentId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String lastName = getColumnSafe(rs, "last_name");
                        String firstName = getColumnSafe(rs, "first_name");
                        String middleName = getColumnSafe(rs, "middle_name");
                        String section = getColumnSafe(rs, "section");

                        String formattedName = lastName + ", " + firstName;
                        if (!middleName.equals("N/A") && !middleName.isEmpty()) {
                            formattedName += " " + middleName;
                        }

                        profileModel.addRow(new Object[]{"Name", formattedName});
                        profileModel.addRow(new Object[]{"Student ID", loggedInStudentId});
                        profileModel.addRow(new Object[]{"Course / Year Level", section});

                        profileModel.fireTableDataChanged();
                        System.out.println("DEBUG: Profile loaded successfully.");
                    } else {
                        System.out.println("DEBUG: No student found with ID: " + loggedInStudentId);
                    }
                }
            }
        } catch (SQLException ex) {
            System.out.println("❌ Database Profile Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void loadLiveGradesAndData() {
        gradesModel.setRowCount(0);
        subjectsModel.setRowCount(0);
        reportCardModel.setRowCount(0);

        String sql = "SELECT * FROM student_grades WHERE student_id = ?";

        try (Connection con = ConnectionString.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, loggedInStudentId);

            try (ResultSet rs = ps.executeQuery()) {

                // Default values if no record is found
                String math = "N/A", science = "N/A", english = "N/A";
                String mStatus = "N/A", sStatus = "N/A", eStatus = "N/A";
                String finalAvg = "N/A", honorStatus = "N/A", overallStatus = "N/A";

                if (rs.next()) {
                    math = getColumnSafe(rs, "math_grade");
                    science = getColumnSafe(rs, "science_grade");
                    english = getColumnSafe(rs, "english_grade");

                    mStatus = calculateStatus(math);
                    sStatus = calculateStatus(science);
                    eStatus = calculateStatus(english);

                    // Add to Grades Table
                    gradesModel.addRow(new Object[]{"English", english, eStatus});
                    gradesModel.addRow(new Object[]{"Math", math, mStatus});
                    gradesModel.addRow(new Object[]{"Science", science, sStatus});

                    // Report Card Calculation
                    try {
                        double m = Double.parseDouble(math);
                        double s = Double.parseDouble(science);
                        double e = Double.parseDouble(english);
                        double avg = (m + s + e) / 3.0;
                        finalAvg = String.format("%.2f", avg);

                        if (avg >= 1.00 && avg <= 1.45) honorStatus = "President's List";
                        else if (avg > 1.45 && avg <= 1.75) honorStatus = "Dean's List";
                        else honorStatus = "None";

                        // Report Card Grade Status display
                        if (eStatus.equals("PENDING") || mStatus.equals("PENDING") || sStatus.equals("PENDING")) {
                            overallStatus = "PENDING";
                        } else if (eStatus.equals("FAILED") || mStatus.equals("FAILED") || sStatus.equals("FAILED")) {
                            overallStatus = "FAILED";
                        } else {
                            overallStatus = "PASSED";
                        }

                    } catch (NumberFormatException nfe) { }
                } else {
                    // If there's still no grade record, still show N/A in the grades table
                    gradesModel.addRow(new Object[]{"English", "N/A", "N/A"});
                    gradesModel.addRow(new Object[]{"Math", "N/A", "N/A"});
                    gradesModel.addRow(new Object[]{"Science", "N/A", "N/A"});
                }

                // Report Card
                reportCardModel.addRow(new Object[]{"Current Year", finalAvg, overallStatus, honorStatus});

                // Load instructors from Faculty table
                String facultySql = "SELECT subject, faculty_name FROM faculty";

                try (PreparedStatement facultyPs = con.prepareStatement(facultySql);
                     ResultSet facultyRs = facultyPs.executeQuery()) {

                    while (facultyRs.next()) {

                        String subject = facultyRs.getString("subject");
                        String instructor = facultyRs.getString("faculty_name");

                        // Keep schedule hardcoded
                        String schedule = "TBA";

                        if (subject.equalsIgnoreCase("English")) {
                            schedule = "Mon 8AM";
                        } else if (subject.equalsIgnoreCase("Math")) {
                            schedule = "Tue 10AM";
                        } else if (subject.equalsIgnoreCase("Science")) {
                            schedule = "Wed 1PM";
                        }

                        subjectsModel.addRow(new Object[]{
                            subject,
                            instructor,
                            schedule
                        });
                    }
                }
                try {
                    loadLiveAttendance(con);
                } catch (SQLException e) {
                    System.err.println("Attendance Load Failed: " + e.getMessage());
                }

                gradesModel.fireTableDataChanged();
                subjectsModel.fireTableDataChanged();
                reportCardModel.fireTableDataChanged();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadLiveAttendance(Connection con) throws SQLException {
        attendanceModel.setRowCount(0);
        String attSql = "SELECT subject, week_1, week_2, week_3, week_4, week_5, " +
                        "week_6, week_7, week_8, week_9, week_10 " +
                        "FROM student_attendance WHERE student_id = ?";

        try (PreparedStatement aps = con.prepareStatement(attSql)) {
            aps.setString(1, loggedInStudentId);
            try (ResultSet ars = aps.executeQuery()) {
                while (ars.next()) {
                    attendanceModel.addRow(new Object[]{
                        ars.getString("subject"),
                        ars.getString("week_1"), ars.getString("week_2"),
                        ars.getString("week_3"), ars.getString("week_4"),
                        ars.getString("week_5"), ars.getString("week_6"),
                        ars.getString("week_7"), ars.getString("week_8"),
                        ars.getString("week_9"), ars.getString("week_10")
                    });
                }
            }
        }
        attendanceModel.fireTableDataChanged();
    }

    private String calculateStatus(String gradeStr) {
        try {
            if (gradeStr == null || gradeStr.equals("N/A") || gradeStr.trim().isEmpty()) {
                return "PENDING";
            }

            double grade = Double.parseDouble(gradeStr);

            // If not yet encoded
            if (grade == 0.00) {
                return "PENDING";
            }

            // Failed condition
            if (grade >= 4.00) {
                return "FAILED";
            }

            return "PASSED";

        } catch (NumberFormatException e) {
            return "PENDING";
        }
    }

    private String getColumnSafe(ResultSet rs, String columnName) {
        try {
            String val = rs.getString(columnName);
            return (val != null) ? val : "N/A";
        } catch (SQLException e) {
            return "N/A";
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnSignOut) {
            LandingPageGUI lp = new LandingPageGUI();
            lp.setVisible(true);
            this.dispose();
            return;
        }

        ProfilePanel.setVisible(false);
        GradesPanel.setVisible(false);
        SubjectsPanel.setVisible(false);
        ReportCardPanel.setVisible(false);
        AttendancePanel.setVisible(false);

        if (e.getSource() == btnProfile) {
            ProfilePanel.setVisible(true);
            setActiveTab(btnProfile, "Student Profile", "Personal details and enrollment information");
        } else if (e.getSource() == btnGrades) {
            GradesPanel.setVisible(true);
            setActiveTab(btnGrades, "Subject Grades", "Final grades and passing status per subject");
        } else if (e.getSource() == btnSubjects) {
            SubjectsPanel.setVisible(true);
            setActiveTab(btnSubjects, "Enrolled Subjects", "Assigned faculty instructors and class schedules");
        } else if (e.getSource() == btnReportCard) {
            ReportCardPanel.setVisible(true);
            setActiveTab(btnReportCard, "Report Card Summary", "General weighted average, status, and academic honors");
        } else if (e.getSource() == btnAttendance) {
            AttendancePanel.setVisible(true);
            setActiveTab(btnAttendance, "Attendance Record", "10-week attendance summary across all subjects");
        }
    }
}
