import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ShoppingList extends JPanel {

    public ShoppingList(CardLayout pages, JPanel mainPanel) {

        setLayout(new BorderLayout());
        setBackground(new Color(182, 214, 255));

        // Page title
        JLabel title = new JLabel("My Shopping List",
                SwingConstants.CENTER);

        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setBorder(
                BorderFactory.createEmptyBorder(30, 0, 20, 0));

        add(title, BorderLayout.NORTH);

        // Main content panel
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setOpaque(false);

        // Input field and Add button
        JPanel inputPanel = new JPanel(new FlowLayout(
                FlowLayout.CENTER, 10, 5));

        inputPanel.setOpaque(false);

        JTextField itemInput = new JTextField(20);
        itemInput.setFont(new Font("SansSerif", Font.PLAIN, 18));
        itemInput.setPreferredSize(new Dimension(250, 40));

        JButton addButton = new JButton("Add to List");
        addButton.setPreferredSize(new Dimension(150, 40));
        addButton.setBackground(new Color(100, 180, 120));
        addButton.setFont(new Font("SansSerif", Font.BOLD, 16));

        inputPanel.add(itemInput);
        inputPanel.add(addButton);

        // Shopping list
        DefaultListModel<String> list = new DefaultListModel<>();
        JList<String> itemList = new JList<>(list);

        itemList.setFont(new Font("SansSerif", Font.PLAIN, 18));
        itemList.setBackground(Color.WHITE);
        itemList.setFixedCellHeight(35);

        itemList.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(itemList);
        scroll.setPreferredSize(new Dimension(480, 250));

        // Add an item
        addButton.addActionListener(e -> {
            String item = itemInput.getText().trim();

            if (!item.isEmpty()) {
                list.addElement("• " + item);
                itemInput.setText("");
            }
        });

        // Press Enter to add an item
        itemInput.addActionListener(e -> addButton.doClick());

        // Check off or remove an item
        itemList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {

                int index = itemList.locationToIndex(e.getPoint());

                if (index != -1 &&
                    itemList.getCellBounds(index, index)
                            .contains(e.getPoint())) {

                    String item = list.getElementAt(index);

                    if (e.getClickCount() == 2) {
                        list.remove(index);

                    } else if (e.getClickCount() == 1) {

                        if (item.startsWith("✓ ")) {
                            item = "• " + item.substring(2);
                        } else {
                            item = "✓ " + item.substring(2);
                        }

                        list.setElementAt(item, index);
                    }
                }
            }
        });

        // Clear List button
        JButton clearButton = new JButton("Clear List");

        clearButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to clear the list?",
                    "Clear List",
                    JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                list.clear();
            }
        });

        // Back to Home button
        JButton back = new JButton("Back to Home");

        back.addActionListener(e -> {
            pages.show(mainPanel, "Home");
        });

        // Bottom button styling
        JButton[] buttons = {clearButton, back};

        for (JButton button : buttons) {
            button.setPreferredSize(new Dimension(190, 45));
            button.setFont(new Font("SansSerif", Font.BOLD, 16));
            button.setIconTextGap(10);
        }

        clearButton.setBackground(new Color(255, 182, 193));
        back.setBackground(new Color(224, 149, 251));

        addButton.setIcon(loadIcon("icons/plus-solid.png"));
        clearButton.setIcon(loadIcon("icons/trash-solid.png"));
        back.setIcon(loadIcon("icons/house-solid.png"));

        // Bottom buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(
                FlowLayout.CENTER, 15, 5));

        buttonPanel.setOpaque(false);

        buttonPanel.add(clearButton);
        buttonPanel.add(back);

        // Instructions
        JLabel instructions = new JLabel(
                "Click to check off | Double-click to remove",
                SwingConstants.CENTER);

        instructions.setFont(
                new Font("SansSerif", Font.PLAIN, 13));

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setOpaque(false);

        bottomPanel.add(instructions, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);

        // Assemble the shopping list
        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Center the content and move it slightly upward
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 100, 0);

        wrapper.add(panel, gbc);

        add(wrapper, BorderLayout.CENTER);
    }
    private ImageIcon loadIcon(String path) {
        ImageIcon icon = new ImageIcon(path);

        Image image = icon.getImage().getScaledInstance(
        22, 22, Image.SCALE_SMOOTH
        );

        return new ImageIcon(image);
    }
}