
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class UserProfile extends JPanel {
        
    private JTextField nameField;
    private JTextField emailField;
    private JTextField userIdField;
    private final Map<String, String> profile = new HashMap<>();
    public UserProfile(CardLayout pages, JPanel userProfile) {

        setLayout(new BorderLayout());
        setBackground(new Color(182, 214, 255));

        // Heading panel
        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        headingPanel.setOpaque(false);
        headingPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));

        JLabel profileIcon = new JLabel(loadIcon("icons/user-solid.png", 65));
        profileIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("User Profile");
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel message = new JLabel("Welcome to the User Page! Please set up your profile here!");
        message.setFont(new Font("SansSerif", Font.PLAIN, 16));
        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        headingPanel.add(profileIcon);
        headingPanel.add(Box.createVerticalStrut(15));
        headingPanel.add(title);
        headingPanel.add(Box.createVerticalStrut(5));
        headingPanel.add(message);
        add(headingPanel, BorderLayout.NORTH);

        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setOpaque(false);
        JPanel fields = new JPanel(new GridLayout(3, 2, 15, 15));
        fields.setOpaque(false);

        nameField = new JTextField(20);
        emailField = new JTextField(20);
        userIdField = new JTextField(20);
        nameField.setEditable(false);
        emailField.setEditable(false);
        userIdField.setEditable(false);

        fields.add(new JLabel("Name:"));
        fields.add(nameField);
        fields.add(new JLabel("Email:"));
        fields.add(emailField);
        fields.add(new JLabel("User ID:"));
        fields.add(userIdField);

        JTextField[] inputs = {nameField, emailField, userIdField};
        for (JTextField input : inputs) {
            input.setFont(new Font("SansSerif", Font.PLAIN, 16));
            input.setPreferredSize(new Dimension(230, 35));
        }

        for (Component component : fields.getComponents()) {
            if (component instanceof JLabel) {
                component.setFont(new Font("SansSerif", Font.BOLD, 16));
            }
        }

        panel.add(fields, BorderLayout.CENTER);

        JButton back = new JButton("Back to Home");
        JButton logOut = new JButton("Log out");

        JButton[] buttons = {back, logOut};
        for (JButton button : buttons){
                button.setPreferredSize(new Dimension(180, 45));
                button.setFont(new Font("SansSerif", Font.BOLD, 16));
                button.setIconTextGap(10);
        }

        back.setBackground(new Color(224, 149, 251));
        back.setIcon(loadIcon("icons/house-solid.png", 24));
        logOut.setBackground(new Color(247, 152, 79));
        logOut.setIcon(loadIcon("icons/arrow-left-solid.png", 24));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(back);
        buttonPanel.add(logOut);

        JLabel savedMessage = new JLabel(" ", SwingConstants.CENTER);
        savedMessage.setFont(new Font("SansSerif", Font.BOLD, 14));
        savedMessage.setForeground(new Color(30, 120, 60));

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 10));
        bottomPanel.setOpaque(false);
        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(savedMessage, BorderLayout.SOUTH);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 20, 40, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        wrapper.add(panel, gbc);
        add(wrapper, BorderLayout.CENTER);

        back.addActionListener(e -> {
            pages.show(userProfile, "Home");
        });

        logOut.addActionListener(e -> {
            pages.show(userProfile, "Auth");
        });
    }

    private ImageIcon loadIcon(String path, int size) {
        ImageIcon icon = new ImageIcon(path);
        if (icon.getIconWidth() <= 0) {
            System.err.println("Icon not found: " + path);
            return null;
        }

        Image image = icon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
        return new ImageIcon(image);
    }

    public void setCurrentUser(Database.Account account){
        nameField.setText(account.name);
        emailField.setText(account.email);
        userIdField.setText(String.valueOf(account.id));
    }
}
