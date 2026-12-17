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

public class InactiveStudentsPage extends JFrame implements ActionListener {

    private ModernButton btnBack, btnActivate, btnSearch;
    private JTable tblStudent;
    private JScrollPane tableScroll;
    private JTextField txtSearchName;

    private DefaultTableModel model;

    public InactiveStudentsPage() {
        UITheme.configureFrame(this, "AcadTrack - Faculty Portal (Inactive Students)", 1024, 764, JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        btnBack = new ModernButton("← Back", ButtonVariant.SECONDARY);
        add(UITheme.createTopBar("Faculty Portal • Archive", "Inactive Students", null, btnBack), BorderLayout.NORTH);

        JPanel workspace = new JPanel(new BorderLayout(20, 0));
        workspace.setOpaque(false);
        workspace.setBorder(new EmptyBorder(20, 24, 24, 24));

        // Sidebar
        RoundedPanel sidebar = new RoundedPanel(16, UITheme.BG_SURFACE, UITheme.BORDER);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(18, 16, 18, 16));
        sidebar.setPreferredSize(new Dimension(235, 0));

        JLabel searchSec = UITheme.createSectionLabel("FIND INACTIVE STUDENT");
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

        JLabel actionSec = UITheme.createSectionLabel("ACCOUNT ACTION");
        actionSec.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(actionSec);
        sidebar.add(Box.createVerticalStrut(8));

        btnActivate = createSidebarBtn("Activate Student", ButtonVariant.SUCCESS);
        sidebar.add(btnActivate);
        sidebar.add(Box.createVerticalGlue());

        workspace.add(sidebar, BorderLayout.WEST);

        // Main Content Card
        RoundedPanel contentCard = new RoundedPanel(16, UITheme.BG_SURFACE, UITheme.BORDER);
        contentCard.setLayout(new BorderLayout(0, 14));
        contentCard.setBorder(new EmptyBorder(20, 22, 22, 22));

        JPanel cardHeader = new JPanel();
        cardHeader.setOpaque(false);
        cardHeader.setLayout(new BoxLayout(cardHeader, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel("Inactive Students");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.TEXT_PRIMARY);
        JLabel subheading = new JLabel("Select an inactive student and click Activate Student to restore access");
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

        // Hide STUDENT ID column
        tblStudent.getColumnModel().getColumn(0).setMinWidth(0);
        tblStudent.getColumnModel().getColumn(0).setMaxWidth(0);
        tblStudent.getColumnModel().getColumn(0).setWidth(0);

        contentCard.add(tableScroll, BorderLayout.CENTER);
        workspace.add(contentCard, BorderLayout.CENTER);
        add(workspace, BorderLayout.CENTER);

        UITheme.bindEnterToButton(txtSearchName, btnSearch);
        btnBack.addActionListener(this);
        btnActivate.addActionListener(this);
        btnSearch.addActionListener(this);

        loadInactiveStudents();
    }

    private ModernButton createSidebarBtn(String text, ButtonVariant variant) {
        ModernButton btn = new ModernButton(text, variant);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(190, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    public void loadInactiveStudents() {
        model.setRowCount(0);
        String sql = "SELECT * FROM students WHERE is_active = 0 ORDER BY last_name ASC";

        try (Connection con = ConnectionString.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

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

                model.addRow(new Object[]{
                        id, lastName, firstName, middleName,
                        section, String.valueOf(sex), birthDate, email
                });
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load inactive students: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnBack) {
            new StudentManagerPage().setVisible(true);
            this.dispose();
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
        } else if (e.getSource() == btnActivate) {
            int selectedRow = tblStudent.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a student to activate.");
                return;
            }

            String studentId  = tblStudent.getValueAt(selectedRow, 0).toString();
            String lastName   = tblStudent.getValueAt(selectedRow, 1).toString();
            String firstName  = tblStudent.getValueAt(selectedRow, 2).toString();

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Activate " + firstName + " " + lastName + "?\n" +
                    "They will be moved back to the active student list.",
                    "Confirm Activate", JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) return;

            String sql = "UPDATE students SET is_active = 1 WHERE student_id = ?";

            try (Connection con = ConnectionString.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, studentId);
                int rows = ps.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(this,
                            firstName + " " + lastName + " has been activated!");
                    loadInactiveStudents(); // refresh table
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to activate student.");
                }

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
            }
        }
    }
}
