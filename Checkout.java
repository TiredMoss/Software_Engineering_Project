import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class Checkout extends JPanel {
    private Map<String, Integer> cart;
    private Map<String, Double> prices; 
    private JPanel itemsPanel;
    private JLabel totalLabel;
    private JPanel paymentPanel;
    private Database.Account currentUser;
    private Runnable onOrderCompleted;
    private int currentOrderId = -1;
    private String lastStatus = "";
    private Timer orderProgressTimer;

    private final Color backgroundColor = new Color(182, 214, 255);
    private final Color greenColor = new Color(100, 180, 120);
    private final Color purpleColor = new Color(224, 149, 251);

    public void setOnOrderCompleted(Runnable action){
        this.onOrderCompleted = action;
    }

    public void setCurrentUser(Database.Account user){
        this.currentUser = user;
    }
    
    public Checkout(CardLayout pages, JPanel mainPanel, Map<String, Integer> cart, Map<String, Double> prices){
        this.cart = cart;
        this.prices = prices;
        setLayout(new BorderLayout());
        setBackground(backgroundColor);
        JLabel title = new JLabel("My Checkout Page");
        title.setIconTextGap(15);
        title.setFont(new Font("Sans", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setOpaque(false);

        itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(Color.white);

        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setPreferredSize(new Dimension(620, 280));
        panel.add(scroll, BorderLayout.CENTER);

        totalLabel = new JLabel("Total: $0.00", SwingConstants.CENTER);
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        totalLabel.setForeground(new Color(35, 65, 100));

        JButton back = createButton("Back to Shopping", purpleColor);
        back.addActionListener(e -> {
            pages.show(mainPanel, "Shopping Page");
        });

        JButton pay = createButton("Pay Now", greenColor);
        pay.addActionListener(e -> {
            showPaymentForm(pages, mainPanel);
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttons.setOpaque(false);
        buttons.add(back);
        buttons.add(pay);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 15));
        bottomPanel.setOpaque(false);
        bottomPanel.add(totalLabel, BorderLayout.NORTH);
        bottomPanel.add(buttons, BorderLayout.SOUTH);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        title.setIcon(loadIcon("icons/cart.png", 40));
        title.setIconTextGap(15);
        back.setIcon(loadIcon("icons/back.png", 22));
        pay.setIcon(loadIcon("icons/checkout.png", 22));
        add(centerPanel(panel, 100), BorderLayout.CENTER);
        refreshCart();

        Timer statusTimer = new Timer(3000, e -> checkOrderStatus());
        statusTimer.start();
    }

    public void refreshCart(){
        itemsPanel.removeAll();
        double total = 0;

        if (cart.isEmpty()){
            JLabel emptyMessage = new JLabel("Your cart is empty! Feel free to browse the items.");
            emptyMessage.setFont(new Font("SansSerif", Font.PLAIN, 16));
            emptyMessage.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
            itemsPanel.add(emptyMessage);
        }

        for (String name : cart.keySet()){
            int quantity = cart.get(name);
            double price = prices.get(name);
            double itemTotal = price * quantity;
            total += itemTotal;

            JLabel item = new JLabel("- " + name + " | Quantity: " + quantity + " | Price: $" + String.format("%.2f", price) + 
            " | Subtotal: $" + String.format("%.2f", itemTotal));
            item.setFont(new Font("SansSerif", Font.PLAIN, 16));
            item.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
            itemsPanel.add(item);
        }

        totalLabel.setText("Total: $" + String.format("%.2f", total));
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

        List<Database.SavedEntry> addresses;
        List<Database.SavedEntry> paymentMethods;
        try {
            addresses = Database.loadAddresses(currentUser.id);
            paymentMethods = Database.loadPaymentLabels(currentUser.id);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading saved information: " + e.getMessage());
            return;
        }

        if (paymentPanel != null){
            mainPanel.remove(paymentPanel);
        }

        paymentPanel = new JPanel(new BorderLayout());
        paymentPanel.setBackground(backgroundColor);
        JLabel title = new JLabel("Payment Information");
        title.setIcon(loadIcon("icons/credit-card-solid.png", 40));
        title.setIconTextGap(15);
        paymentPanel.add(title, BorderLayout.NORTH);

        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setOpaque(false);

        JPanel fields = new JPanel(new GridLayout(0, 2, 15, 15));
        fields.setOpaque(false);

        JTextField nameField = new JTextField();
        JComboBox<String> addressDropdown = new JComboBox<>();
        JTextField addressField = new JTextField();
        JCheckBox saveAddress = new JCheckBox("Save this address");
        JComboBox<String> paymentDropdown = new JComboBox<>();
        JTextField paymentField = new JTextField();
        JCheckBox savePayment = new JCheckBox("Save this payment method");

        saveAddress.setOpaque(false);
        savePayment.setOpaque(false);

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

        fields.add(new JLabel("Full Name:"));
        fields.add(nameField);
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

        for (Component component : fields.getComponents()){
            component.setFont(new Font("SansSerif", Font.PLAIN, 16));
            if (component instanceof JLabel){
                component.setFont(new Font("SansSerif", Font.BOLD, 16));
            } else if(component instanceof JTextField || component instanceof JComboBox){
                component.setPreferredSize(new Dimension(280, 35));
            }
        }

        JButton pay = createButton("Confirm Pay", greenColor);
        JButton back = createButton("Back to Checkout", purpleColor);
        pay.setIcon(loadIcon("icons/circle-check-solid.png", 22));
        back.setIcon(loadIcon("icons/arrow-left-solid.png", 22));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttons.setOpaque(false);
        buttons.add(back);
        buttons.add(pay);
        panel.add(fields, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        paymentPanel.add(panel, BorderLayout.CENTER);

        back.addActionListener(e -> {
            pages.show(mainPanel, "Checkout");
        });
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

                double orderTotal = 0;
                for (String itemName : cart.keySet()){
                    orderTotal += prices.get(itemName) * cart.get(itemName);
                }

                int orderId = Database.saveOrder(currentUser.id, name, address, payment, orderTotal);
                currentOrderId = orderId;
                lastStatus = "Placed";
                showOrderStatusPopup(orderId, "Placed");
                startOrderProgression(orderId);

                if (onOrderCompleted != null){
                    onOrderCompleted.run();
                }else{
                    cart.clear();
                }

                refreshCart();
                pages.show(mainPanel, "Home");
            } catch (SQLException ex){
                JOptionPane.showMessageDialog(paymentPanel, "Error saving information: " + ex.getMessage());
            }
        });

        mainPanel.add(paymentPanel, "Payment");
        pages.show(mainPanel, "Payment");
    }


    private void showOrderStatusPopup(int orderId, String status){
        String message;
        switch (status){
            case "Placed":
                message = "Your order has been completed!";
                break;

            case "Processing":
                message = "Your order is now being prepared!";
                break;

            case "Shipped":
                message = "Your order has been shipped!";
                break;

            case "Delivered":
                message = "Your order has been delivered. Enjoy your purchase!";
                break;

            default:
                message = "Your order status has been updated to: " + status;
                break;
        }

        JOptionPane.showMessageDialog(this, "Order #" + orderId + "\n\n" + message, "Order Status Update", JOptionPane.INFORMATION_MESSAGE);
    }

    private void checkOrderStatus(){
        if (currentOrderId == -1){
            return;
        }
        try {
            String currentStatus = Database.getOrderStatus(currentOrderId);
            if (!currentStatus.equals(lastStatus)){
                lastStatus = currentStatus;
                showOrderStatusPopup(currentOrderId, currentStatus);
            }
        } catch (SQLException ex){
            System.out.println("Error checking order status: " + ex.getMessage());
        }
    }

    private void startOrderProgression(int orderId){
        if (orderProgressTimer != null){
            orderProgressTimer.stop();
        }

        String[] statuses = {"Processing", "Shipped", "Delivered"};
        int[] currentStep = {0};
        orderProgressTimer = new Timer(5000, e -> {
            if (currentStep[0] < statuses.length){
                String newStatus = statuses[currentStep[0]];
                try {
                    Database.updateOrderStatus(orderId, newStatus);
                    currentStep[0]++;
                } catch (SQLException ex){
                    orderProgressTimer.stop();
                    JOptionPane.showMessageDialog(this, "Error updating order status: " + ex.getMessage());
                }
            }

            if (currentStep[0] >= statuses.length){
                orderProgressTimer.stop();
            }
        });

        orderProgressTimer.start();
    }

    private JLabel createTitle(String text){
        JLabel title = new JLabel(text, SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(new Color(35, 65, 100));
        title.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));
        return title;
    }

    private JButton createButton(String text, Color color){
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setBackground(color);
        button.setPreferredSize(new Dimension(210, 45));
        button.setIconTextGap(10);
        return button;
    }

    private JPanel centerPanel(JPanel panel, int bottomSpacing){
        JPanel wrapper = new JPanel(new GridLayout());
        wrapper.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, bottomSpacing, 0);
        wrapper.add(panel, gbc);
        return wrapper;
    }

    private ImageIcon loadIcon(String path, int size){
        ImageIcon icon = new ImageIcon(path);
        if (icon.getIconWidth() <= 0){
            System.err.println("Icon not found: " + path);
            return null;
        }

        Image image = icon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
        return new ImageIcon(image);
    }
}