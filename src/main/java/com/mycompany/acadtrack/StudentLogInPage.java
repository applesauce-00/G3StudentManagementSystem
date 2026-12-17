package com.mycompany.acadtrack;

import com.mycompany.acadtrack.ui.UITheme;
import com.mycompany.acadtrack.ui.UITheme.BrandLogo;
import com.mycompany.acadtrack.ui.UITheme.ButtonVariant;
import com.mycompany.acadtrack.ui.UITheme.ModernButton;
import com.mycompany.acadtrack.ui.UITheme.RoundedPanel;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class StudentLogInPage extends JFrame implements ActionListener {

    private JLabel lblTitle, lblSubtitle, lblId, lblPassword;
    private JTextField txtId;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPassword;
    private JButton btnLogin, btnBack;

    StudentLogInPage() {
        UITheme.configureFrame(this, "AcadTrack - Student Portal", 1024, 764, JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top bar with Back button
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 16));
        topBar.setOpaque(false);
        btnBack = new ModernButton("← Back", ButtonVariant.SECONDARY);
        btnBack.setPreferredSize(new Dimension(100, 36));
        topBar.add(btnBack);
        add(topBar, BorderLayout.NORTH);

        // Centered login card
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        RoundedPanel card = new RoundedPanel(20, UITheme.BG_SURFACE, UITheme.BORDER);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(36, 44, 36, 44));
        card.setPreferredSize(new Dimension(450, 460));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        BrandLogo logo = new BrandLogo(52);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(logo);
        header.add(Box.createVerticalStrut(14));

        lblTitle = new JLabel("Student Portal");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(lblTitle);
        header.add(Box.createVerticalStrut(4));

        lblSubtitle = new JLabel("Sign in with your Student ID to view your records");
        lblSubtitle.setFont(UITheme.FONT_BODY);
        lblSubtitle.setForeground(UITheme.TEXT_SECONDARY);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(lblSubtitle);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 24, 0);
        card.add(header, gbc);

        // Student ID
        lblId = UITheme.createFieldLabel("Student ID");
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(lblId, gbc);

        txtId = new JTextField();
        UITheme.styleTextField(txtId);
        txtId.setPreferredSize(new Dimension(320, 40));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(txtId, gbc);

        // Password
        lblPassword = UITheme.createFieldLabel("Password");
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(lblPassword, gbc);

        txtPassword = new JPasswordField();
        UITheme.styleTextField(txtPassword);
        txtPassword.setPreferredSize(new Dimension(320, 40));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(txtPassword, gbc);

        // Show password toggle
        chkShowPassword = new JCheckBox("Show password");
        UITheme.styleCheckBox(chkShowPassword);
        chkShowPassword.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 13));
        chkShowPassword.setForeground(UITheme.TEXT_SECONDARY);
        char defaultEcho = txtPassword.getEchoChar();
        chkShowPassword.addActionListener(ev ->
                txtPassword.setEchoChar(chkShowPassword.isSelected() ? (char) 0 : defaultEcho));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 20, 0);
        card.add(chkShowPassword, gbc);

        // Login button
        btnLogin = new ModernButton("Sign In", ButtonVariant.PRIMARY);
        btnLogin.setPreferredSize(new Dimension(320, 44));
        btnLogin.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 14));
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(btnLogin, gbc);

        center.add(card);
        add(center, BorderLayout.CENTER);

        UITheme.bindEnterToButton(txtId, btnLogin);
        UITheme.bindEnterToButton(txtPassword, btnLogin);

        btnBack.addActionListener(this);
        btnLogin.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnBack) {
            LandingPageGUI lp = new LandingPageGUI();
            FrameSizeNavigation.navigate(this, lp);
        } else if (e.getSource() == btnLogin) {

            String id = txtId.getText().trim();
            String pass = new String(txtPassword.getPassword()).trim();

            if (id.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields!");
                return;
            }

            int result = StudentDataManager.validateLogin(id, pass);

            switch (result) {

                case 0:
                    JOptionPane.showMessageDialog(this, "Login Successful!");

                    StudentDataManager.loadStudentsFromDatabase();

                    StudentLandingPage slp = new StudentLandingPage(id);
                    slp.setVisible(true);
                    this.dispose();
                    break;

                case 1:
                    JOptionPane.showMessageDialog(this,
                            "Incorrect password for this Student ID!",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE);
                    break;

                case 2:
                    JOptionPane.showMessageDialog(this,
                            "Student ID not found!",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE);
                    break;

                case 3:
                    JOptionPane.showMessageDialog(this,
                            "Your Student Account is inactive.",
                            "Access Denied",
                            JOptionPane.WARNING_MESSAGE);
                    break;
            }
        }
    }
}
