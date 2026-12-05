import javax.swing.*;
import java.awt.*;
<<<<<<< HEAD
import java.util.HashMap;
=======
>>>>>>> 7f7de96 (changed the pages style and layouts)
import java.util.Map;
import java.util.List;
import java.sql.SQLException;

public class Checkout extends JPanel {

    private Map<String, Integer> cart;
    private Map<String, Double> prices;
    private JPanel itemsPanel;
    private JLabel totalLabel;
<<<<<<< HEAD
    
    public Checkout(CardLayout pages, JPanel mainPanel, Map<String, Integer> cart, Map<String, Double> prices){
=======
    private JPanel paymentPanel;
    private Database.Account currentUser;

    private final Color backgroundColor = new Color(182, 214, 255);
    private final Color greenColor = new Color(100, 180, 120);
    private final Color purpleColor = new Color(224, 149, 251);

    public void setCurrentUser(Database.Account user) {
        this.currentUser = user;
    }

    // Checkout page
    public Checkout(CardLayout pages, JPanel mainPanel,
                    Map<String, Integer> cart,
                    Map<String, Double> prices) {

>>>>>>> 7f7de96 (changed the pages style and layouts)
        this.cart = cart;
        this.prices = prices;

        setLayout(new BorderLayout());
        setBackground(backgroundColor);

        // Page title
        JLabel title = createTitle("My Checkout Page");
        add(title, BorderLayout.NORTH);

        // Main content panel
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setOpaque(false);

        // Cart items
        itemsPanel = new JPanel();
        itemsPanel.setLayout(
                new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setPreferredSize(new Dimension(620, 280));

        panel.add(scroll, BorderLayout.CENTER);

        // Total price
        totalLabel = new JLabel("Total: $0.00",
                SwingConstants.CENTER);

        totalLabel.setFont(
                new Font("SansSerif", Font.BOLD, 24));

        totalLabel.setForeground(new Color(35, 65, 100));

        // Back button
        JButton back = createButton(
                "Back to Shopping", purpleColor);

        back.addActionListener(e -> {
            pages.show(mainPanel, "Shopping Page");
        });

        // Pay button
        JButton pay = createButton("Pay Now", greenColor);

        pay.addActionListener(e -> {
            showPaymentForm(pages, mainPanel);
        });

        // Keep buttons next to each other
        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 5));

        buttons.setOpaque(false);
        buttons.add(back);
        buttons.add(pay);

        // Total and buttons underneath the cart
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 15));
        bottomPanel.setOpaque(false);

        bottomPanel.add(totalLabel, BorderLayout.NORTH);
        bottomPanel.add(buttons, BorderLayout.SOUTH);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        title.setIcon(loadIcon("icons/cart.png", 40));
        title.setIconTextGap(15);

        back.setIcon(loadIcon("icons/back.png", 22));
        pay.setIcon(loadIcon("icons/checkout.png", 22));

        // Center the checkout content
        add(centerPanel(panel, 100), BorderLayout.CENTER);

        refreshCart();
    }

    // Refresh the shopping cart
    public void refreshCart() {

        itemsPanel.removeAll();

        double total = 0;

        if (cart.isEmpty()) {

            JLabel emptyMessage = new JLabel(
                    "Your cart is empty! Feel free to browse the items.");

            emptyMessage.setFont(
                    new Font("SansSerif", Font.PLAIN, 16));

            emptyMessage.setBorder(
                    BorderFactory.createEmptyBorder(20, 15, 20, 15));

            itemsPanel.add(emptyMessage);
        }

        for (String name : cart.keySet()) {

            int quantity = cart.get(name);
            double price = prices.get(name);
            double itemTotal = price * quantity;

            total += itemTotal;

            JLabel item = new JLabel(
                    name
                    + " | Quantity: " + quantity
                    + " | Price: $" + String.format("%.2f", price)
                    + " | Subtotal: $" + String.format("%.2f", itemTotal)
            );

            item.setFont(
                    new Font("SansSerif", Font.PLAIN, 16));

            item.setBorder(
                    BorderFactory.createEmptyBorder(12, 15, 12, 15));

            itemsPanel.add(item);
        }

        totalLabel.setText(
                "Total: $" + String.format("%.2f", total));

        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

<<<<<<< HEAD
    private void showPaymentForm(CardLayout pages, JPanel mainPanel){
        JPanel paymentPanel = new JPanel();
        paymentPanel.setLayout(new GridLayout(0, 2, 10, 10));
        JLabel title = new JLabel("Payment Information");
        title.setFont(new Font("Sans", Font.BOLD, 22));

        JTextField nameField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField cityField = new JTextField();
        JTextField zipField = new JTextField();
        JTextField cardField = new JTextField();
        JTextField expirationField = new JTextField();
        JPasswordField cvvField = new JPasswordField();

        paymentPanel.add(title);
        paymentPanel.add(new JLabel(""));
        paymentPanel.add(new JLabel("Full Name:"));
        paymentPanel.add(nameField);
        paymentPanel.add(new JLabel("Street Address:"));
        paymentPanel.add(addressField);
        paymentPanel.add(new JLabel("City:"));
        paymentPanel.add(cityField);
        paymentPanel.add(new JLabel("Zip Code:"));
        paymentPanel.add(zipField);
        paymentPanel.add(new JLabel("Card Number:"));
        paymentPanel.add(cardField);
        paymentPanel.add(new JLabel("Expiration Date:"));
        paymentPanel.add(expirationField);
        paymentPanel.add(new JLabel("CVV:"));
        paymentPanel.add(cvvField);
=======
    // Payment page
    private void showPaymentForm(CardLayout pages,
                                 JPanel mainPanel) {

        if (currentUser == null) {

            JOptionPane.showMessageDialog(this,
                    "Please log in to proceed with payment.");

            pages.show(mainPanel, "Auth");
            return;
        }

        if (cart.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Your cart is empty! Please add items before proceeding to payment.");

            return;
        }
        title.setIcon(loadIcon("icons/crdit-card-solid.png", 40));
        title.setIconTextGap(15);

        back.setIcon(loadIcon("icons/arrow-left-solid.png", 22));
        pay.setIcon(loadIcon("icons/circle-check-solid.png", 22));

        // Load saved information
        List<Database.SavedEntry> addresses;
        List<Database.SavedEntry> paymentMethods;

        try {

            addresses = Database.loadAddresses(currentUser.id);
            paymentMethods = Database.loadPaymentLabels(currentUser.id);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Error loading saved information: "
                    + e.getMessage());

            return;
        }

        // Remove the previous payment page
        if (paymentPanel != null) {
            mainPanel.remove(paymentPanel);
        }

        paymentPanel = new JPanel(new BorderLayout());
        paymentPanel.setBackground(backgroundColor);

        // Payment page title
        JLabel title = createTitle("Payment Information");
        title.setIcon(loadIcon("icons/credit-card-solid.png", 40));
        title.setIconTextGap(15);

        paymentPanel.add(title, BorderLayout.NORTH);

        // Main form
        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setOpaque(false);

        // Form fields
        JPanel fields = new JPanel(
                new GridLayout(0, 2, 15, 15));

        fields.setOpaque(false);

        JTextField nameField = new JTextField(20);

        JComboBox<String> addressDropdown = new JComboBox<>();
        JTextField addressField = new JTextField(20);
        JCheckBox saveAddress = new JCheckBox("Save this address");

        JComboBox<String> paymentDropdown = new JComboBox<>();
        JTextField paymentField = new JTextField(20);

        JCheckBox savePayment = new JCheckBox(
                "Save this payment method");

        // Make checkboxes match the background
        saveAddress.setOpaque(false);
        savePayment.setOpaque(false);

        // Populate saved addresses
        addressDropdown.addItem("Enter new address");

        for (Database.SavedEntry address : addresses) {
            addressDropdown.addItem(address.label);
        }

        // Populate saved payment methods
        paymentDropdown.addItem("Enter new payment method");

        for (Database.SavedEntry payment : paymentMethods) {
            paymentDropdown.addItem(payment.label);
        }

        // Address dropdown action
        addressDropdown.addActionListener(e -> {

            int selected = addressDropdown.getSelectedIndex();

            if (selected == 0) {
                addressField.setText("");

            } else if (selected > 0) {
                addressField.setText(
                        addresses.get(selected - 1).label);
            }
        });

        // Payment dropdown action
        paymentDropdown.addActionListener(e -> {

            int selected = paymentDropdown.getSelectedIndex();

            if (selected == 0) {
                paymentField.setText("");

            } else if (selected > 0) {
                paymentField.setText(
                        paymentMethods.get(selected - 1).label);
            }
        });

        // Add labels and fields
        fields.add(new JLabel("Full Name:"));
        fields.add(nameField);
>>>>>>> 7f7de96 (changed the pages style and layouts)

        fields.add(new JLabel("Saved Addresses:"));
        fields.add(addressDropdown);

        fields.add(new JLabel("Delivery Address:"));
        fields.add(addressField);

        fields.add(new JLabel(""));
        fields.add(saveAddress);

        fields.add(new JLabel("Saved Payment Methods:"));
        fields.add(paymentDropdown);

        fields.add(new JLabel("Payment Method:"));
        fields.add(paymentField);

        fields.add(new JLabel(""));
        fields.add(savePayment);

        // Style the form components
        for (Component component : fields.getComponents()) {

            component.setFont(
                    new Font("SansSerif", Font.PLAIN, 16));

            if (component instanceof JLabel) {

                component.setFont(
                        new Font("SansSerif", Font.BOLD, 16));

            } else if (component instanceof JTextField ||
                       component instanceof JComboBox) {

                component.setPreferredSize(
                        new Dimension(280, 35));
            }
        }

        // Payment buttons
        JButton back = createButton(
        "Back to Checkout", purpleColor);

        JButton pay = createButton(
        "Confirm Pay", greenColor);

        // Button icons
        back.setIcon(loadIcon("icons/arrow-left-solid.png", 22));
        pay.setIcon(loadIcon("icons/circle-check-solid.png", 22));

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 5));

        buttons.setOpaque(false);
        buttons.add(back);
        buttons.add(pay);

        // Back to checkout
        back.addActionListener(e -> {
            pages.show(mainPanel, "Checkout");
        });

        // Confirm payment
        pay.addActionListener(e -> {

            String name = nameField.getText().trim();
            String address = addressField.getText().trim();
            String payment = paymentField.getText().trim();

            if (name.isEmpty() ||
                address.isEmpty() ||
                payment.isEmpty()) {

                JOptionPane.showMessageDialog(paymentPanel,
                        "Please fill in all the blanks.");

                return;
            }

            try {

                if (addressDropdown.getSelectedIndex() == 0
                        && saveAddress.isSelected()) {

                    Database.addAddress(currentUser.id, address);
                }

                if (paymentDropdown.getSelectedIndex() == 0
                        && savePayment.isSelected()) {

                    Database.addPaymentLabel(currentUser.id, payment);
                }

                JOptionPane.showMessageDialog(paymentPanel,
                        "Your order has been completed!");

                cart.clear();
                refreshCart();

                pages.show(mainPanel, "Home");

            } catch (SQLException ex) {

                JOptionPane.showMessageDialog(paymentPanel,
                        "Error saving information: "
                        + ex.getMessage());
            }
        });

        // Assemble the payment form
        panel.add(fields, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        // Center the payment form
        paymentPanel.add(
                centerPanel(panel, 100),
                BorderLayout.CENTER);

        mainPanel.add(paymentPanel, "Payment");
        pages.show(mainPanel, "Payment");
    }

    // Reusable title styling
    private JLabel createTitle(String text) {

        JLabel title = new JLabel(text, SwingConstants.CENTER);

        title.setFont(
                new Font("SansSerif", Font.BOLD, 32));

        title.setForeground(new Color(35, 65, 100));

        title.setBorder(
                BorderFactory.createEmptyBorder(30, 0, 20, 0));

        return title;
    }

    // Reusable button styling
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 16));

        button.setBackground(color);
        button.setPreferredSize(new Dimension(210, 45));
        button.setIconTextGap(10);

        return button;
    }

    // Reusable method to center a panel
    private JPanel centerPanel(JPanel panel, int bottomSpacing) {

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(0, 0, bottomSpacing, 0);

        wrapper.add(panel, gbc);

        return wrapper;
    }
    private ImageIcon loadIcon(String path, int size) {

        ImageIcon icon = new ImageIcon(path);

        if (icon.getIconWidth() <= 0) {
            System.err.println("Icon not found: " + path);
            return null;
        }

        Image image = icon.getImage().getScaledInstance(
                size, size, Image.SCALE_SMOOTH);

        return new ImageIcon(image);
    }

}