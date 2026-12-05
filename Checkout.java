import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Checkout extends JPanel {

    private Map<String, Integer> cart;
    private Map<String, Double> prices;
    private JPanel itemsPanel;
    private JLabel totalLabel;
    private JPanel paymentPanel;
    private Database.Account currentUser;

    public void setCurrentUser(Database.Account user){
        this.currentUser = user;
    }
    
    public Checkout(CardLayout pages, JPanel mainPanel, Map<String, Integer> cart, Map<String, Double> prices){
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

    private void showPaymentForm(CardLayout pages, JPanel mainPanel){
        if (currentUser == null){
            JOptionPane.showMessageDialog(this, "Please log in to proceed with payment.");
            pages.show(mainPanel, "Auth");
            return;
        }

        if (cart.isEmpty()){
            JOptionPane.showMessageDialog(this, "Your cart is empty! Please add items before proceeding to payment.");
            return;
        }
        
        if (paymentPanel != null){
            mainPanel.remove(paymentPanel);
        }

        paymentPanel = new JPanel();
        paymentPanel.setLayout(new GridLayout(0, 2, 10, 10));
        paymentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        paymentPanel.setLayout(new GridLayout(0, 2, 10, 10));
        paymentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel title = new JLabel("Payment Information");
        title.setFont(new Font("Sans", Font.BOLD, 22));

        JComboBox<String> addressDropdown = new JComboBox<>();
        JTextField addressField = new JTextField();
        JCheckBox saveAddress = new JCheckBox("Save this address");
        JComboBox<String> paymentDropdown = new JComboBox<>();
        JTextField paymentField = new JTextField();
        JCheckBox savePayment = new JCheckBox("Save this payment method");
        JTextField nameField = new JTextField();

        List<Database.SavedEntry> addresses;
        List<Database.SavedEntry> paymentMethods;
        try {
            addresses = Database.loadAddresses(currentUser.id);
            paymentMethods = Database.loadPaymentLabels(currentUser.id);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading saved information: " + e.getMessage());
            return;
        }

        addressDropdown.addItem("Enter new address");
        for (Database.SavedEntry address : addresses){
            addressDropdown.addItem(address.label);
        }
        paymentDropdown.addItem("Enter new payment method");
        for (Database.SavedEntry payment : paymentMethods){
            paymentDropdown.addItem(payment.label);
        }

        addressDropdown.addActionListener(e -> {
            int selected = addressDropdown.getSelectedIndex();
            if (selected == 0){
                addressField.setText("");
            }else if (selected > 0){
                addressField.setText(addresses.get(selected - 1).label);
            }
        });

        paymentDropdown.addActionListener(e -> {
            int selected = paymentDropdown.getSelectedIndex();
            if (selected == 0){
                paymentField.setText("");
            }else if (selected > 0){
                paymentField.setText(paymentMethods.get(selected - 1).label);
            }
        });

        paymentPanel.add(title);
        paymentPanel.add(new JLabel(""));
        paymentPanel.add(new JLabel("Full Name:"));
        paymentPanel.add(nameField);
        paymentPanel.add(new JLabel("Saved Addresses:"));
        paymentPanel.add(addressDropdown);
        paymentPanel.add(new JLabel("Delivery Address:"));
        paymentPanel.add(addressField);
        paymentPanel.add(new JLabel(""));
        paymentPanel.add(saveAddress);
        paymentPanel.add(new JLabel("Saved Payment Methods:"));
        paymentPanel.add(paymentDropdown);
        paymentPanel.add(new JLabel("Payment Method:"));
        paymentPanel.add(paymentField);
        paymentPanel.add(new JLabel(""));
        paymentPanel.add(savePayment);

        JButton pay = new JButton("Confirm Pay");
        JButton back = new JButton("Back to Checkout");
        paymentPanel.add(back);
        paymentPanel.add(pay);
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
                payment.isEmpty()){
                JOptionPane.showMessageDialog(paymentPanel, "Please fill in all the blanks.");
                return;
            }
            
            try {
                if (addressDropdown.getSelectedIndex() == 0 && saveAddress.isSelected()){
                    Database.addAddress(currentUser.id, address);
                }

                if (paymentDropdown.getSelectedIndex() == 0 && savePayment.isSelected()){
                    Database.addPaymentLabel(currentUser.id, payment);
                }

                JOptionPane.showMessageDialog(paymentPanel, "Your order has been completed!");
                cart.clear();
                refreshCart();
                pages.show(mainPanel, "Home");
            } catch (SQLException ex){
                JOptionPane.showMessageDialog(paymentPanel, "Error saving information: " + ex.getMessage());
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