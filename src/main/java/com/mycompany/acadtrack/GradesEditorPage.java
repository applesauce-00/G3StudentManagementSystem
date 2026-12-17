package com.mycompany.acadtrack;

import com.mycompany.acadtrack.ui.UITheme;
import com.mycompany.acadtrack.ui.UITheme.ButtonVariant;
import com.mycompany.acadtrack.ui.UITheme.ModernButton;
import com.mycompany.acadtrack.ui.UITheme.RoundedPanel;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class GradesEditorPage extends JFrame implements ActionListener {

    private JLabel lblEditing, lblSubject;
    private ModernButton btnAttendance, btnStudents, btnGrades;
    private ModernButton btnSave, btnCancel, btnSearch;
    private JTable tblGrades;
    private JScrollPane tableScroll;
    private JTextField txtSearchName;

    private DefaultTableModel model;
    private GradesManagerPage parent;
    private int selectedRow;

    GradesEditorPage(GradesManagerPage parent, int selectedRow, DefaultTableModel model) {

        this.parent = parent;
        this.selectedRow = selectedRow;
        this.model = model;

        UITheme.configureFrame(this, "AcadTrack - Faculty Portal (Grades Editor)", 1024, 764, JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top Navigation Bar (disabled while editing)
        btnAttendance = new ModernButton("Attendance", ButtonVariant.NAV);
        btnAttendance.setEnabled(false);
        btnStudents = new ModernButton("Students", ButtonVariant.NAV);
        btnStudents.setEnabled(false);
        btnGrades = new ModernButton("Grades", ButtonVariant.NAV_ACTIVE);
        btnGrades.setEnabled(false);

        add(UITheme.createFacultyTopBar(SessionManager.subject, btnAttendance, btnStudents, btnGrades, null),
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

        JLabel searchSec = UITheme.createSectionLabel("VERIFY STUDENT");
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

        btnSearch = createSidebarBtn("Search", ButtonVariant.PRIMARY);
        sidebar.add(btnSearch);
        sidebar.add(Box.createVerticalStrut(22));

        // Editing Subject Info Box
        RoundedPanel subjectBox = new RoundedPanel(12, UITheme.PRIMARY_LIGHT, new Color(191, 219, 254));
        subjectBox.setLayout(new BoxLayout(subjectBox, BoxLayout.Y_AXIS));
        subjectBox.setBorder(new EmptyBorder(12, 14, 12, 14));
        subjectBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        subjectBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblEditing = new JLabel("EDITING SUBJECT");
        lblEditing.setFont(UITheme.FONT_SECTION);
        lblEditing.setForeground(UITheme.PRIMARY);
        lblSubject = new JLabel(SessionManager.subject.toUpperCase());
        lblSubject.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 16));
        lblSubject.setForeground(UITheme.PRIMARY_DARK);
        subjectBox.add(lblEditing);
        subjectBox.add(Box.createVerticalStrut(2));
        subjectBox.add(lblSubject);
        sidebar.add(subjectBox);

        sidebar.add(Box.createVerticalGlue());

        btnSave = createSidebarBtn("Save & Exit", ButtonVariant.SUCCESS);
        sidebar.add(btnSave);
        sidebar.add(Box.createVerticalStrut(8));

        btnCancel = createSidebarBtn("Cancel", ButtonVariant.DANGER);
        sidebar.add(btnCancel);

        workspace.add(sidebar, BorderLayout.WEST);

        // Main Content Card
        RoundedPanel contentCard = new RoundedPanel(16, UITheme.BG_SURFACE, UITheme.BORDER);
        contentCard.setLayout(new BorderLayout(0, 14));
        contentCard.setBorder(new EmptyBorder(20, 22, 22, 22));

        JPanel cardHeader = new JPanel();
        cardHeader.setOpaque(false);
        cardHeader.setLayout(new BoxLayout(cardHeader, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel("Grades Editor");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.TEXT_PRIMARY);
        JLabel subheading = new JLabel("Double-click the highlighted " + SessionManager.subject + " cell to enter a grade (1.00 – 5.00), then click Save & Exit");
        subheading.setFont(UITheme.FONT_BODY);
        subheading.setForeground(UITheme.TEXT_SECONDARY);
        cardHeader.add(heading);
        cardHeader.add(Box.createVerticalStrut(2));
        cardHeader.add(subheading);
        contentCard.add(cardHeader, BorderLayout.NORTH);

        // Columns mirror GradesManagerPage exactly (index 0 = STUDENT ID hidden)
        String[] columns = {
            "STUDENT ID", // index 0 — hidden
            "NAME",       // index 1
            "SECTION",    // index 2
            "MATH",       // index 3
            "SCIENCE",    // index 4
            "ENGLISH",    // index 5
            "GWA",        // index 6
            "STATUS"      // index 7
        };

        DefaultTableModel editorModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                // Only allow editing the column matching the faculty's subject
                switch (SessionManager.subject.toUpperCase()) {
                    case "MATH":
                        return col == 3;
                    case "SCIENCE":
                        return col == 4;
                    case "ENGLISH":
                        return col == 5;
                    default:
                        return false;
                }
            }
        };

        // Populate editor with the selected row from parent model (indices 0–7)
        editorModel.addRow(new Object[]{
            model.getValueAt(selectedRow, 0), // STUDENT ID
            model.getValueAt(selectedRow, 1), // NAME
            model.getValueAt(selectedRow, 2), // SECTION
            model.getValueAt(selectedRow, 3), // MATH
            model.getValueAt(selectedRow, 4), // SCIENCE
            model.getValueAt(selectedRow, 5), // ENGLISH
            model.getValueAt(selectedRow, 6), // GWA
            model.getValueAt(selectedRow, 7)  // STATUS
        });

        tblGrades = new JTable(editorModel);
        tableScroll = new JScrollPane(tblGrades);
        UITheme.styleTable(tblGrades, tableScroll);

        tblGrades.getColumnModel().getColumn(0).setMinWidth(0);
        tblGrades.getColumnModel().getColumn(0).setMaxWidth(0);
        tblGrades.getColumnModel().getColumn(0).setWidth(0);

        // Highlight the editable subject cell and grey out non-editable cells
        tblGrades.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                c.setBorder(new EmptyBorder(0, 12, 0, 12));
                boolean editable = table.getModel().isCellEditable(row, col);
                if (!isSelected) {
                    if (editable) {
                        c.setBackground(UITheme.PRIMARY_LIGHT);
                        c.setForeground(UITheme.PRIMARY_DARK);
                        c.setFont(UITheme.FONT_BODY_BOLD);
                    } else if (col == 7 && value != null) {
                        c.setBackground(UITheme.BG_SUBTLE);
                        String st = value.toString().trim();
                        c.setFont(UITheme.FONT_BODY_BOLD);
                        if ("PASSED".equalsIgnoreCase(st)) {
                            c.setForeground(UITheme.SUCCESS_TEXT);
                        } else if ("FAILED".equalsIgnoreCase(st)) {
                            c.setForeground(UITheme.DANGER_TEXT);
                        } else {
                            c.setForeground(UITheme.WARNING_TEXT);
                        }
                    } else {
                        c.setBackground(UITheme.BG_SUBTLE);
                        c.setForeground(UITheme.TEXT_MUTED);
                        c.setFont(UITheme.FONT_BODY);
                    }
                }
                return c;
            }
        });

        contentCard.add(tableScroll, BorderLayout.CENTER);
        workspace.add(contentCard, BorderLayout.CENTER);
        add(workspace, BorderLayout.CENTER);

        UITheme.bindEnterToButton(txtSearchName, btnSearch);
        btnSave.addActionListener(this);
        btnCancel.addActionListener(this);
        btnSearch.addActionListener(this);
    }

    private ModernButton createSidebarBtn(String text, ButtonVariant variant) {
        ModernButton btn = new ModernButton(text, variant);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(190, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnCancel) {
            parent.setVisible(true);
            dispose();
        } else if (e.getSource() == btnSave) {

            if (tblGrades.isEditing()) {
                tblGrades.getCellEditor().stopCellEditing();
            }

            DefaultTableModel editorModel = (DefaultTableModel) tblGrades.getModel();

            String studentId = editorModel.getValueAt(0, 0).toString();
            String name = editorModel.getValueAt(0, 1).toString();
            String section = editorModel.getValueAt(0, 2).toString();

            double math, science, english;

            try {
                math = Double.parseDouble(editorModel.getValueAt(0, 3).toString());
                science = Double.parseDouble(editorModel.getValueAt(0, 4).toString());
                english = Double.parseDouble(editorModel.getValueAt(0, 5).toString());

                // Validate only the subject this faculty is responsible for
                String sub = SessionManager.subject.toUpperCase();
                double gradeToValidate = sub.equals("MATH") ? math
                        : sub.equals("SCIENCE") ? science
                        : english;

                if (gradeToValidate < 1.0 || gradeToValidate > 5.0) {
                    JOptionPane.showMessageDialog(this,
                            SessionManager.subject + " grade must be between 1.00 and 5.00!",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

            } catch (NumberFormatException | NullPointerException ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid entry detected! Please type numeric grades only.\n"
                        + "Letters and special formatting characters are prohibited.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // GWA and status are only meaningful when all 3 grades are entered
            // If the other subjects are still 0.0 (PENDING), show a neutral status
            double gwa = (math + science + english) / 3.0;

            String status;
            if (math == 0.0 || science == 0.0 || english == 0.0) {
                status = "PENDING"; // not all grades are in yet
            } else if (math >= 4.00 || science >= 4.00 || english >= 4.00) {
                status = "FAILED";
            } else if (gwa <= 3.00) {
                status = "PASSED";
            } else {
                status = "FAILED";
            }

            // Push computed values back into the editor table
            editorModel.setValueAt(String.format("%.2f", gwa), 0, 6);
            editorModel.setValueAt(status, 0, 7);

            // Sync back into the parent GradesManagerPage table
            model.setValueAt(String.format("%.2f", math), selectedRow, 3);
            model.setValueAt(String.format("%.2f", science), selectedRow, 4);
            model.setValueAt(String.format("%.2f", english), selectedRow, 5);
            model.setValueAt(String.format("%.2f", gwa), selectedRow, 6);
            model.setValueAt(status, selectedRow, 7);

            boolean ok = GradesDataManager.updateGrade(
                    studentId, name, section,
                    math, science, english, gwa, status
            );

            if (ok) {
                JOptionPane.showMessageDialog(this, "Saved successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Database update failed! Check console for detailed errors.");
            }

            parent.loadGradesFromDatabase();
            parent.setVisible(true);
            dispose();
        } else if (e.getSource() == btnSearch) {
            String search = txtSearchName.getText().trim();

            if (search.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a last name to search.");
                return;
            }

            String fullName = tblGrades.getValueAt(0, 1).toString();
            String lastName = fullName.split(",")[0].trim();

            if (lastName.equalsIgnoreCase(search)) {
                tblGrades.setRowSelectionInterval(0, 0);
                JOptionPane.showMessageDialog(this, "Student found!");
            } else {
                JOptionPane.showMessageDialog(this, "Student not found!");
            }
        }
    }
}
