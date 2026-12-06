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
    private Runnable onOrderCompleted;
    private int currentOrderId = -1;
    private String lastStatus = "";
    private Timer orderProgressTimer;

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
        JLabel title = new JLabel("My Checkout Page");
        title.setFont(new Font("Sans", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(itemsPanel);
        add(scroll, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout());
        totalLabel = new JLabel("Total: $0.00");
        totalLabel.setFont(new Font("Sans", Font.BOLD, 20));

        JButton back = new JButton("Back to Shopping");
        back.setBackground(new Color(182, 214, 255));
        back.addActionListener(e -> {
            pages.show(mainPanel, "Shopping Page");
        });

        JButton pay = new JButton("Pay Now");
        pay.setFont(new Font("Sans", Font.BOLD, 16));
        pay.setBackground(new Color(186, 221, 252));
        pay.addActionListener(e -> {
            showPaymentForm(pages, mainPanel);
        });

        bottomPanel.add(totalLabel);
        bottomPanel.add(back);
        bottomPanel.add(pay);
        add(bottomPanel, BorderLayout.SOUTH);
        refreshCart();

        Timer statusTimer = new Timer(3000, e -> checkOrderStatus());
        statusTimer.start();
    }

    public void refreshCart(){
        itemsPanel.removeAll();
        double total = 0;

        if (cart.isEmpty()){
            itemsPanel.add(new JLabel("Your cart is empty! Feel free to browse the items."));
        }

        for (String name : cart.keySet()){
            int quantity = cart.get(name);
            double price = prices.get(name);
            double itemTotal = price * quantity;
            total += itemTotal;

            JLabel item = new JLabel("- " + name + " | Quantity: " + quantity + " | Price: $" + String.format("%.2f", price) + 
            " | Subtotal: $" + String.format("%.2f", itemTotal));
            item.setFont(new Font("Sans", Font.PLAIN, 16));
            item.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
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
}