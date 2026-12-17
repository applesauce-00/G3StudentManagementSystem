package com.mycompany.acadtrack;

import com.mycompany.acadtrack.attendancedatamanager.TableandDataLogic;
import com.mycompany.acadtrack.ui.UITheme;
import com.mycompany.acadtrack.ui.UITheme.ButtonVariant;
import com.mycompany.acadtrack.ui.UITheme.ModernButton;
import com.mycompany.acadtrack.ui.UITheme.RoundedPanel;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

/**
 * Shared base frame for subject-specific faculty attendance pages.
 */
public abstract class BaseAttendancePage extends JFrame implements ActionListener {

    private final String subject;
    private ModernButton btnAttendance, btnStudents, btnGrades, btnSignOut;
    private ModernButton btnMath, btnScience, btnEnglish, btnSave;
    private JTable tblStudent;
    private JScrollPane tableScroll;
    private JComboBox<String> attendanceBox;
    private DefaultTableModel tableModel;

    protected BaseAttendancePage(String subject) {
        this.subject = subject;

        UITheme.configureFrame(this, "AcadTrack - Faculty Portal (Attendance - " + subject + ")", 1024, 764, JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        btnAttendance = new ModernButton("Attendance", ButtonVariant.NAV_ACTIVE);
        btnAttendance.setEnabled(false);
        btnStudents = new ModernButton("Students", ButtonVariant.NAV);
        btnGrades = new ModernButton("Grades", ButtonVariant.NAV);
        btnSignOut = new ModernButton("Sign Out", ButtonVariant.DANGER);

        add(UITheme.createFacultyTopBar(SessionManager.subject, btnAttendance, btnStudents, btnGrades, btnSignOut),
                BorderLayout.NORTH);

        JPanel workspace = new JPanel(new BorderLayout(20, 0));
        workspace.setOpaque(false);
        workspace.setBorder(new EmptyBorder(20, 24, 24, 24));

        // Sidebar
        RoundedPanel sidebar = new RoundedPanel(16, UITheme.BG_SURFACE, UITheme.BORDER);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(18, 16, 18, 16));
        sidebar.setPreferredSize(new Dimension(210, 0));

        JLabel subjSec = UITheme.createSectionLabel("SUBJECTS");
        subjSec.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(subjSec);
        sidebar.add(Box.createVerticalStrut(8));

        String facultySubject = SessionManager.subject.toUpperCase();
        String currentUpper = subject.toUpperCase();

        btnMath = UITheme.createSidebarButton("Math", currentUpper.equals("MATH") ? ButtonVariant.SIDEBAR_ACTIVE : ButtonVariant.SIDEBAR, 176);
        btnMath.setEnabled(!currentUpper.equals("MATH"));
        btnMath.setVisible(facultySubject.equals("MATH"));
        sidebar.add(btnMath);

        btnScience = UITheme.createSidebarButton("Science", currentUpper.equals("SCIENCE") ? ButtonVariant.SIDEBAR_ACTIVE : ButtonVariant.SIDEBAR, 176);
        btnScience.setEnabled(!currentUpper.equals("SCIENCE"));
        btnScience.setVisible(facultySubject.equals("SCIENCE"));
        sidebar.add(btnScience);

        btnEnglish = UITheme.createSidebarButton("English", currentUpper.equals("ENGLISH") ? ButtonVariant.SIDEBAR_ACTIVE : ButtonVariant.SIDEBAR, 176);
        btnEnglish.setEnabled(!currentUpper.equals("ENGLISH"));
        btnEnglish.setVisible(facultySubject.equals("ENGLISH"));
        sidebar.add(btnEnglish);

        sidebar.add(Box.createVerticalStrut(20));
        JLabel actSec = UITheme.createSectionLabel("ACTIONS");
        actSec.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(actSec);
        sidebar.add(Box.createVerticalStrut(8));

        btnSave = UITheme.createSidebarButton("Save Changes", ButtonVariant.SUCCESS, 176);
        sidebar.add(btnSave);
        sidebar.add(Box.createVerticalGlue());

        workspace.add(sidebar, BorderLayout.WEST);

        // Content Card
        RoundedPanel contentCard = new RoundedPanel(16, UITheme.BG_SURFACE, UITheme.BORDER);
        contentCard.setLayout(new BorderLayout(0, 14));
        contentCard.setBorder(new EmptyBorder(20, 22, 22, 22));

        JPanel cardHeader = new JPanel();
        cardHeader.setOpaque(false);
        cardHeader.setLayout(new BoxLayout(cardHeader, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(subject + " Attendance");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.TEXT_PRIMARY);
        JLabel subheading = new JLabel("Click any week cell to select Absent, Present, or Excused, then click Save Changes");
        subheading.setFont(UITheme.FONT_BODY);
        subheading.setForeground(UITheme.TEXT_SECONDARY);
        cardHeader.add(heading);
        cardHeader.add(Box.createVerticalStrut(2));
        cardHeader.add(subheading);
        contentCard.add(cardHeader, BorderLayout.NORTH);

        attendanceBox = new JComboBox<>();
        attendanceBox.addItem("Absent");
        attendanceBox.addItem("Present");
        attendanceBox.addItem("Excused");
        UITheme.styleComboBox(attendanceBox);

        String[] columns = {"NAME", "WEEK 1", "WEEK 2", "WEEK 3", "WEEK 4", "WEEK 5",
                            "WEEK 6", "WEEK 7", "WEEK 8", "WEEK 9", "WEEK 10"};

        tableModel = new DefaultTableModel(null, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 1;
            }
        };

        tblStudent = new JTable(tableModel);
        tblStudent.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tableScroll = new JScrollPane(tblStudent);

        TableandDataLogic.setupAttendanceTable(tblStudent, tableModel, attendanceBox);
        UITheme.styleTable(tblStudent, tableScroll);
        tblStudent.getColumnModel().getColumn(0).setPreferredWidth(160);
        for (int i = 1; i < tblStudent.getColumnCount(); i++) {
            tblStudent.getColumnModel().getColumn(i).setPreferredWidth(80);
        }
        TableandDataLogic.loadData(tableModel, subject, this);

        contentCard.add(tableScroll, BorderLayout.CENTER);
        workspace.add(contentCard, BorderLayout.CENTER);
        add(workspace, BorderLayout.CENTER);

        btnMath.addActionListener(this);
        btnScience.addActionListener(this);
        btnEnglish.addActionListener(this);
        btnStudents.addActionListener(this);
        btnGrades.addActionListener(this);
        btnSignOut.addActionListener(this);
        btnSave.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSave) {
            TableandDataLogic.saveData(tblStudent, tableModel, subject, this);
        } else if (e.getSource() == btnMath) {
            FrameSizeNavigation.navigate(this, new AttendanceMathPage());
        } else if (e.getSource() == btnScience) {
            FrameSizeNavigation.navigate(this, new AttendanceSciencePage());
        } else if (e.getSource() == btnEnglish) {
            FrameSizeNavigation.navigate(this, new AttendanceEnglishPage());
        } else if (e.getSource() == btnStudents) {
            FrameSizeNavigation.navigate(this, new StudentManagerPage());
        } else if (e.getSource() == btnGrades) {
            FrameSizeNavigation.navigate(this, new GradesManagerPage());
        } else if (e.getSource() == btnSignOut) {
            SessionManager.clear();
            FrameSizeNavigation.navigate(this, new LandingPageGUI());
        }
    }
}
