package com.github.leonhad.forms;

import com.github.leonhad.utils.Constants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class AboutForm extends JDialog {

    public AboutForm(Frame owner) {
        super(owner);
        setResizable(false);

        setTitle("About");

        var panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        var image = new JLabel();
        var icon = Toolkit.getDefaultToolkit().getImage(MainForm.class.getResource("/images/icon.png"));
        image.setIcon(new ImageIcon(icon.getScaledInstance(64, 64, Image.SCALE_SMOOTH)));
        addCentered(panel, image, 0, false);

        var title = new JLabel(Constants.TITLE);
        title.setFont(new Font(title.getFont().getName(), Font.BOLD, title.getFont().getSize() * 2));
        addCentered(panel, title, 1, false);

        addCentered(panel, new JLabel("Version " + Constants.VERSION), 2, true);

        var hyperlink = new JLabel("https://github.com/leonhad/comic-info-editor");
        hyperlink.setForeground(Color.BLUE.darker());
        hyperlink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        hyperlink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    Desktop.getDesktop().browse(new URI("https://github.com/leonhad/comic-info-editor"));
                } catch (IOException | URISyntaxException e1) {
                    // Not used.
                }
            }
        });

        addCentered(panel, hyperlink, 3, false);

        addCentered(panel, new JLabel("Licence: Apache License Version 2.0 "), 4, true);

        var okButton = new JButton("OK");
        okButton.addActionListener(e -> dispose());
        addCentered(panel, okButton, 5, true);

        okButton.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    dispose();
                }
            }
        });

        this.setContentPane(panel);
        setVisible(true);
        pack();

        setLocationRelativeTo(owner);
    }

    private static void addCentered(JPanel panel, Component component, int row, boolean gapBelow) {
        var constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.insets = new Insets(0, 0, gapBelow ? 10 : 0, 0);
        panel.add(component, constraints);
    }
}
