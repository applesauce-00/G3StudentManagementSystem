package com.mycompany.acadtrack;

import com.mycompany.acadtrack.databaseconnection.ConnectionString;
import com.mycompany.acadtrack.ui.UITheme;
import com.mycompany.acadtrack.ui.UITheme.BrandLogo;
import com.mycompany.acadtrack.ui.UITheme.ButtonVariant;
import com.mycompany.acadtrack.ui.UITheme.ModernButton;
import com.mycompany.acadtrack.ui.UITheme.RoundedPanel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AddStudentPage extends JFrame implements ActionListener {

    private JLabel lblTitle, lblStudentId, lblLastName, lblFirstName,
            lblMiddleName, lblSection, lblSex, lblBirthDate,
            lblEmail, lblPassword, lblStatus;

    private JTextField txtStudentId, txtLastName, txtFirstName, txtMiddleName, txtSection, txtEmail;
    private JPasswordField txtPassword;
    private JComboBox<String> cboSex;
    private BirthDatePanel birthDatePanel;

    private JCheckBox chkActive;

    private ModernButton btnAdd, btnCancel;

    public AddStudentPage() {
        UITheme.configureFrame(this, "AcadTrack - Add Student", 760, 700, JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(24, 24, 24, 24));

        RoundedPanel card = new RoundedPanel(18, UITheme.BG_SURFACE, UITheme.BORDER);
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(26, 32, 26, 32));
        card.setPreferredSize(new Dimension(660, 600));

        // Card Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        header.setOpaque(false);
        header.add(new BrandLogo(38));
        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        lblTitle = new JLabel("Add New Student");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Create a student profile and initialize subject records");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);
        headerText.add(lblTitle);
        headerText.add(subtitle);
        header.add(headerText);
        card.add(header, BorderLayout.NORTH);

        // Two-column Form Grid
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;

        lblStudentId = UITheme.createFieldLabel("Student ID (Auto-generated)");
        txtStudentId = new JTextField(generateRandomStudentId());
        UITheme.styleReadOnlyField(txtStudentId);

        lblSection = UITheme.createFieldLabel("Section *");
        txtSection = new JTextField();
        UITheme.styleTextField(txtSection);

        lblLastName = UITheme.createFieldLabel("Last Name *");
        txtLastName = new JTextField();
        UITheme.styleTextField(txtLastName);

        lblFirstName = UITheme.createFieldLabel("First Name *");
        txtFirstName = new JTextField();
        UITheme.styleTextField(txtFirstName);

        lblMiddleName = UITheme.createFieldLabel("Middle Name");
        txtMiddleName = new JTextField();
        UITheme.styleTextField(txtMiddleName);

        lblSex = UITheme.createFieldLabel("Sex *");
        cboSex = new JComboBox<>(new String[]{"Male", "Female"});
        UITheme.styleComboBox(cboSex);
        cboSex.setPreferredSize(new Dimension(200, 36));

        lblBirthDate = UITheme.createFieldLabel("Birth Date (MM / DD / YYYY) *");
        birthDatePanel = new BirthDatePanel();

        lblEmail = UITheme.createFieldLabel("Email Address *");
        txtEmail = new JTextField();
        UITheme.styleTextField(txtEmail);

        lblPassword = UITheme.createFieldLabel("Password *");
        txtPassword = new JPasswordField();
        UITheme.styleTextField(txtPassword);

        lblStatus = UITheme.createFieldLabel("Account Status");
        chkActive = new JCheckBox("Active Student");
        chkActive.setSelected(true);
        UITheme.styleCheckBox(chkActive);

        addFieldPair(form, gbc, 0, lblStudentId, txtStudentId, lblSection, txtSection);
        addFieldPair(form, gbc, 1, lblLastName, txtLastName, lblFirstName, txtFirstName);
        addFieldPair(form, gbc, 2, lblMiddleName, txtMiddleName, lblSex, cboSex);
        addFieldPair(form, gbc, 3, lblBirthDate, birthDatePanel, lblEmail, txtEmail);
        addFieldPair(form, gbc, 4, lblPassword, txtPassword, lblStatus, chkActive);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        card.add(formScroll, BorderLayout.CENTER);

        // Footer Buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        btnCancel = new ModernButton("Cancel", ButtonVariant.SECONDARY);
        btnCancel.setPreferredSize(new Dimension(110, 40));
        btnAdd = new ModernButton("Add Student", ButtonVariant.PRIMARY);
        btnAdd.setPreferredSize(new Dimension(140, 40));
        actions.add(btnCancel);
        actions.add(btnAdd);
        card.add(actions, BorderLayout.SOUTH);

        outer.add(card);
        add(outer, BorderLayout.CENTER);

        btnAdd.addActionListener(this);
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

    private String generateRandomStudentId() {
        String prefix = "STU-";
        int randomNum = (int) (Math.random() * 900000) + 100000;
        return prefix + randomNum;
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnAdd) {

            String studentId = txtStudentId.getText().trim();
            String lastName = txtLastName.getText().trim();
            String firstName = txtFirstName.getText().trim();
            String middleName = txtMiddleName.getText().trim();
            String section = txtSection.getText().trim();
            String email = txtEmail.getText().trim();
            String password = new String(txtPassword.getPassword()).trim();
            String sexStr = (String) cboSex.getSelectedItem();

            int isActive = chkActive.isSelected() ? 1 : 0;

            // Validation
            if (studentId.isEmpty() || lastName.isEmpty()
                    || firstName.isEmpty() || section.isEmpty()
                    || email.isEmpty() || password.isEmpty() || sexStr == null) {

                JOptionPane.showMessageDialog(this, "Please fill all required fields!");
                return;
            }

            if (!email.contains("@")) {
                JOptionPane.showMessageDialog(this, "Invalid email address! Must contain '@'");
                return;
            }

            String birthDate = birthDatePanel.getBirthDate();
            char sexChar = (sexStr.equalsIgnoreCase("Male")) ? 'M' : 'F';

            String sql = "INSERT INTO students (student_id, last_name, first_name, middle_name, section, sex, birth_date, email, password, is_active) "
                       + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (Connection con = ConnectionString.getConnection();
                 PreparedStatement student = con.prepareStatement(sql)) {

                student.setString(1, studentId);
                student.setString(2, lastName);
                student.setString(3, firstName);
                student.setString(4, middleName);
                student.setString(5, section);
                student.setString(6, String.valueOf(sexChar));
                student.setString(7, birthDate);
                student.setString(8, email);
                student.setString(9, password);
                student.setInt(10, isActive);

                student.executeUpdate();

                Student s = new Student(
                        studentId, lastName, firstName, middleName,
                        section, sexChar, birthDate, email, password
                );

                StudentDataManager.addStudent(s);

                JOptionPane.showMessageDialog(this, "Student Added Successfully!");

                new StudentManagerPage().setVisible(true);
                this.dispose();

            } catch (SQLException sqlException) {

                if (sqlException.getErrorCode() == 1062) {
                    JOptionPane.showMessageDialog(this,
                            "Student ID already exists!",
                            "Duplicate Entry",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Database Error: " + sqlException.getMessage());
                }
            }
        }

        if (e.getSource() == btnCancel) {
            new StudentManagerPage().setVisible(true);
            dispose();
        }
    }
}
