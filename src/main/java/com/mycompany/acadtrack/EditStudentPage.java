package com.mycompany.acadtrack;

import com.mycompany.acadtrack.databaseconnection.ConnectionString;
import com.mycompany.acadtrack.ui.UITheme;
import com.mycompany.acadtrack.ui.UITheme.BrandLogo;
import com.mycompany.acadtrack.ui.UITheme.ButtonVariant;
import com.mycompany.acadtrack.ui.UITheme.ModernButton;
import com.mycompany.acadtrack.ui.UITheme.RoundedPanel;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class EditStudentPage extends JFrame implements ActionListener {

    private JLabel lblTitle, lblStudentId, lblLastName, lblFirstName, lblMiddleName, lblSection, lblSex, lblBirthDate, lblEmail, lblStatus;
    private JTextField txtStudentId, txtLastName, txtFirstName, txtMiddleName, txtSection, txtEmail;
    private JComboBox<String> cboSex;
    private BirthDatePanel birthDatePanel;
    private JCheckBox chkActive;
    private ModernButton btnEdit, btnCancel;

    public EditStudentPage(String studentId, String lastName, String firstName, String middleName,
                           String section, String sex, String birthDate, String email, int isActive) {

        UITheme.configureFrame(this, "AcadTrack - Edit Student", 760, 660, JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(24, 24, 24, 24));

        RoundedPanel card = new RoundedPanel(18, UITheme.BG_SURFACE, UITheme.BORDER);
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(26, 32, 26, 32));
        card.setPreferredSize(new Dimension(660, 560));

        // Card Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        header.setOpaque(false);
        header.add(new BrandLogo(38));
        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        lblTitle = new JLabel("Edit Student");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Update student profile details or account status");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);
        headerText.add(lblTitle);
        headerText.add(subtitle);
        header.add(headerText);
        card.add(header, BorderLayout.NORTH);

        // Form Grid
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;

        lblStudentId = UITheme.createFieldLabel("Student ID");
        txtStudentId = new JTextField(studentId);
        UITheme.styleReadOnlyField(txtStudentId);

        lblSection = UITheme.createFieldLabel("Section *");
        txtSection = new JTextField(section);
        UITheme.styleTextField(txtSection);

        lblLastName = UITheme.createFieldLabel("Last Name *");
        txtLastName = new JTextField(lastName);
        UITheme.styleTextField(txtLastName);

        lblFirstName = UITheme.createFieldLabel("First Name *");
        txtFirstName = new JTextField(firstName);
        UITheme.styleTextField(txtFirstName);

        lblMiddleName = UITheme.createFieldLabel("Middle Name");
        txtMiddleName = new JTextField(middleName);
        UITheme.styleTextField(txtMiddleName);

        lblSex = UITheme.createFieldLabel("Sex *");
        cboSex = new JComboBox<>(new String[]{"Male", "Female"});
        cboSex.setSelectedItem(sex);
        UITheme.styleComboBox(cboSex);
        cboSex.setPreferredSize(new Dimension(200, 36));

        lblBirthDate = UITheme.createFieldLabel("Birth Date (MM / DD / YYYY) *");
        birthDatePanel = new BirthDatePanel();
        birthDatePanel.setBirthDate(birthDate);

        lblEmail = UITheme.createFieldLabel("Email Address *");
        txtEmail = new JTextField(email);
        UITheme.styleTextField(txtEmail);

        lblStatus = UITheme.createFieldLabel("Account Status");
        chkActive = new JCheckBox("Active Student");
        chkActive.setSelected(isActive == 1);
        UITheme.styleCheckBox(chkActive);

        addFieldPair(form, gbc, 0, lblStudentId, txtStudentId, lblSection, txtSection);
        addFieldPair(form, gbc, 1, lblLastName, txtLastName, lblFirstName, txtFirstName);
        addFieldPair(form, gbc, 2, lblMiddleName, txtMiddleName, lblSex, cboSex);
        addFieldPair(form, gbc, 3, lblBirthDate, birthDatePanel, lblEmail, txtEmail);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.insets = new Insets(12, 0, 4, 12);
        form.add(lblStatus, gbc);

        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 0, 12);
        form.add(chkActive, gbc);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        card.add(formScroll, BorderLayout.CENTER);

        // Footer Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        btnCancel = new ModernButton("Cancel", ButtonVariant.SECONDARY);
        btnCancel.setPreferredSize(new Dimension(110, 40));
        btnEdit = new ModernButton("Save Changes", ButtonVariant.PRIMARY);
        btnEdit.setPreferredSize(new Dimension(140, 40));
        actions.add(btnCancel);
        actions.add(btnEdit);
        card.add(actions, BorderLayout.SOUTH);

        outer.add(card);
        add(outer, BorderLayout.CENTER);

        btnEdit.addActionListener(this);
        btnCancel.addActionListener(this);
    }

    private void addFieldPair(JPanel panel, GridBagConstraints gbc, int rowPair,
                              JLabel leftLbl, JComponent leftComp,
                              JLabel rightLbl, JComponent rightComp) {
        int yLabel = rowPair * 2;
        int yInput = yLabel + 1;

        gbc.gridx = 0;
        gbc.gridy = yLabel;
        gbc.insets = new Insets(rowPair == 0 ? 0 : 12, 0, 4, 12);
        panel.add(leftLbl, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(rowPair == 0 ? 0 : 12, 12, 4, 0);
        panel.add(rightLbl, gbc);

        gbc.gridx = 0;
        gbc.gridy = yInput;
        gbc.insets = new Insets(0, 0, 0, 12);
        panel.add(leftComp, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 12, 0, 0);
        panel.add(rightComp, gbc);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnEdit) {
            String studentId = txtStudentId.getText().trim();
            String lastName   = txtLastName.getText().trim();
            String firstName  = txtFirstName.getText().trim();
            String middleName = txtMiddleName.getText().trim();
            String section    = txtSection.getText().trim();
            String email      = txtEmail.getText().trim();
            String sex        = (String) cboSex.getSelectedItem();
            String birthDate  = birthDatePanel.getBirthDate();
            int    isActive   = chkActive.isSelected() ? 1 : 0;

            // Validate required fields
            if (studentId.isEmpty() || lastName.isEmpty() || firstName.isEmpty() ||
                section.isEmpty() || email.isEmpty() || sex == null || birthDate.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "All fields are required! Please fill in all information.",
                        "Missing Information", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!email.contains("@")) {
                JOptionPane.showMessageDialog(this, "Invalid email address!");
                return;
            }

            // If marking inactive, ask for confirmation first
            if (isActive == 0) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "You are setting this student as Inactive.\n" +
                        "They will be moved to the Inactive Students list.\nContinue?",
                        "Confirm Inactive", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm != JOptionPane.YES_OPTION) return;
            }

            try (Connection con = ConnectionString.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "UPDATE students SET last_name=?, first_name=?, middle_name=?, " +
                     "section=?, sex=?, birth_date=?, email=?, is_active=? WHERE student_id=?")) {

                ps.setString(1, lastName);
                ps.setString(2, firstName);
                ps.setString(3, middleName);
                ps.setString(4, section);
                ps.setString(5, sex);
                ps.setString(6, birthDate);
                ps.setString(7, email);
                ps.setInt(8, isActive);
                ps.setString(9, studentId);

                int rowsUpdated = ps.executeUpdate();

                if (rowsUpdated > 0) {
                    JOptionPane.showMessageDialog(this, "Student updated successfully!");
                    new StudentManagerPage().setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "No student found with ID: " + studentId);
                }

            } catch (SQLException sqlException) {
                sqlException.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database Error: " + sqlException.getMessage());
            }

        } else if (e.getSource() == btnCancel) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to cancel?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                new StudentManagerPage().setVisible(true);
                this.dispose();
            }
        }
    }
}
