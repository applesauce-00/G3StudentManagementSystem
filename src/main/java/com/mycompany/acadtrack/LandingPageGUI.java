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

public class LandingPageGUI extends JFrame implements ActionListener {

    private JLabel lblTitle, lblSubtitle;
    private JButton btnStudent, btnFaculty;

    LandingPageGUI() {
        UITheme.configureFrame(this, "AcadTrack", 1024, 764, JFrame.EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());

        RoundedPanel card = new RoundedPanel(20, UITheme.BG_SURFACE, UITheme.BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(44, 52, 44, 52));
        card.setPreferredSize(new Dimension(460, 440));

        BrandLogo logo = new BrandLogo(64);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(logo);
        card.add(Box.createVerticalStrut(20));

        lblTitle = new JLabel("AcadTrack");
        lblTitle.setFont(UITheme.FONT_DISPLAY);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(8));

        JLabel tagline = new JLabel("Academic Records, Grades & Attendance Portal");
        tagline.setFont(UITheme.FONT_SUBTITLE);
        tagline.setForeground(UITheme.TEXT_SECONDARY);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(tagline);
        card.add(Box.createVerticalStrut(32));

        lblSubtitle = new JLabel("Choose your portal to continue");
        lblSubtitle.setFont(UITheme.FONT_LABEL);
        lblSubtitle.setForeground(UITheme.TEXT_MUTED);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblSubtitle);
        card.add(Box.createVerticalStrut(14));

        btnStudent = new ModernButton("Student Portal", ButtonVariant.PRIMARY);
        btnStudent.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnStudent.setPreferredSize(new Dimension(340, 46));
        btnStudent.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnStudent.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 14));
        card.add(btnStudent);
        card.add(Box.createVerticalStrut(12));

        btnFaculty = new ModernButton("Faculty Portal", ButtonVariant.SECONDARY);
        btnFaculty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnFaculty.setPreferredSize(new Dimension(340, 46));
        btnFaculty.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnFaculty.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 14));
        card.add(btnFaculty);

        card.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Select a role to sign in to your account");
        footer.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 12));
        footer.setForeground(UITheme.TEXT_MUTED);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(footer);

        add(card);

        btnFaculty.addActionListener(this);
        btnStudent.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnFaculty) {
            FacultyLogInPage flp = new FacultyLogInPage();
            FrameSizeNavigation.navigate(this, flp);
        } else if (e.getSource() == btnStudent) {
            StudentLogInPage slp = new StudentLogInPage();
            FrameSizeNavigation.navigate(this, slp);
        }
    }
}
