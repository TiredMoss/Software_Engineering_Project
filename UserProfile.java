
import javax.swing.*;
import java.awt.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class UserProfile extends JPanel {

    private final Map<String, String> profile = new HashMap<>();
    public UserProfile(CardLayout pages, JPanel userProfile) {

        setLayout(new BorderLayout());
        setBackground(new Color(182, 214, 255));

       // Heading panel
        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(
                new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        headingPanel.setOpaque(false);

        JLabel title = new JLabel("User Profile");
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel message = new JLabel(
                "Welcome! Please set up your profile here.");

        message.setFont(new Font("SansSerif", Font.PLAIN, 16));
        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        headingPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 0, 20, 0));

        JLabel profileIcon = new JLabel(
                loadIcon("icons/user-solid.png", 65));

        profileIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        headingPanel.add(profileIcon);
        headingPanel.add(Box.createVerticalStrut(15));
        headingPanel.add(title);

        headingPanel.add(message);

        add(headingPanel, BorderLayout.NORTH);

        // Main profile panel
        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setOpaque(false);

        // Profile fields
        JPanel fields = new JPanel(new GridLayout(3, 2, 15, 15));
        fields.setOpaque(false);

        JTextField nameField = new JTextField(20);
        JTextField phoneField = new JTextField(20);
        JTextField emailField = new JTextField(20);

        fields.add(new JLabel("Name:"));
        fields.add(nameField);

        fields.add(new JLabel("Email:"));
        fields.add(emailField);

        fields.add(new JLabel("Phone Number:"));
        fields.add(phoneField);

        // Style the input fields
        JTextField[] inputs = {
            nameField, emailField, phoneField
        };

        for (JTextField input : inputs) {
            input.setFont(new Font("SansSerif", Font.PLAIN, 16));
            input.setPreferredSize(new Dimension(230, 35));
        }

        // Style the labels
        for (Component component : fields.getComponents()) {
            if (component instanceof JLabel) {
                component.setFont(
                        new Font("SansSerif", Font.BOLD, 16));
            }
        }

        // Create buttons
        JButton saveButton = new JButton("Save Profile");
        JButton back = new JButton("Back to Home");

        JButton[] buttons = {saveButton, back};

        for (JButton button : buttons) {
            button.setPreferredSize(new Dimension(180, 45));
            button.setFont(new Font("SansSerif", Font.BOLD, 16));
            button.setIconTextGap(10);
        }

        saveButton.setBackground(new Color(100, 180, 120));
        back.setBackground(new Color(224, 149, 251));
        saveButton.setIcon(loadIcon("icons/cloud-solid.png",24));
        back.setIcon(loadIcon("icons/house-solid.png",24));

        // Button panel
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 5));

        buttonPanel.setOpaque(false);

        buttonPanel.add(saveButton);
        buttonPanel.add(back);

        // Saved message
        JLabel savedMessage = new JLabel(" ",
                SwingConstants.CENTER);

        savedMessage.setFont(
                new Font("SansSerif", Font.BOLD, 14));

        savedMessage.setForeground(new Color(30, 120, 60));

        // Bottom panel
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 10));
        bottomPanel.setOpaque(false);

        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(savedMessage, BorderLayout.SOUTH);

        // Save profile information
        saveButton.addActionListener(e -> {

            String name = nameField.getText();
            String phonenumber = phoneField.getText();
            String email = emailField.getText();

            profile.put("Name", name);
            profile.put("Phone Number", phonenumber);
            profile.put("Email", email);

            savedMessage.setText(
                    "Profile saved! Welcome, " + name + "!");
        });

        // Navigate back to home
        back.addActionListener(e -> {
            pages.show(userProfile, "Home");
        });

        // Assemble the profile form
        panel.add(fields, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Center the entire profile form
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 200, 0);

        wrapper.add(panel, gbc);

        add(wrapper, BorderLayout.CENTER);
    }
    private ImageIcon loadIcon(String path, int size) {
        ImageIcon icon = new ImageIcon(path);
        if(icon.getIconWidth() <= 0){
           System.err.println("Icon not found: " + path);
           return null;
        }

        Image image = icon.getImage().getScaledInstance(
                size, size, Image.SCALE_SMOOTH);

         return new ImageIcon(image);
    }
}