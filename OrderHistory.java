
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class OrderHistory extends JPanel {
    private int userId;
    private final CardLayout pages;
    private final JPanel mainPanel;
    private final JPanel ordersPanel;

    public OrderHistory(CardLayout pages, JPanel mainPanel, int userId) {
        this.pages = pages;
        this.mainPanel = mainPanel;
        this.userId = userId;

        setLayout(new BorderLayout());
        setBackground(new Color(182, 214, 255));

        JLabel title = new JLabel("My Previous Orders");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBorder(BorderFactory.createEmptyBorder(25, 10, 20, 10));
        add(title, BorderLayout.NORTH);

        ordersPanel = new JPanel();
        ordersPanel.setLayout(new BoxLayout(ordersPanel, BoxLayout.Y_AXIS));
        ordersPanel.setBackground(new Color(182, 214, 255));

        JScrollPane scrollPane = new JScrollPane(ordersPanel);
        add(scrollPane, BorderLayout.CENTER);

        JButton backButton = new JButton("Back to Home");
        backButton.setBackground(new Color(224, 149, 251));
        backButton.setPreferredSize(new Dimension(190,45));
        backButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        backButton.addActionListener(e -> {
            pages.show(mainPanel, "Home");
        });

        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER));

        bottomPanel.setOpaque(false);
        bottomPanel.add(backButton);

        // Main content panel
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setOpaque(false);

        scrollPane.setPreferredSize(new Dimension(600, 300));

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Center the content
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 150, 0);

        wrapper.add(panel, gbc);

        add(wrapper, BorderLayout.CENTER);

        refreshOrders();
    }
    
   

    public void setUserId(int userId){
        this.userId = userId;
        refreshOrders();
    }

    public void refreshOrders() {
        ordersPanel.removeAll();
        try {
            List<Database.Order> orders = Database.loadOrders(userId);
            if (orders.isEmpty()) {
                JLabel emptyLabel = new JLabel("You haven't placed any orders yet.");
                emptyLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
                emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                ordersPanel.add(Box.createVerticalStrut(30));
                ordersPanel.add(emptyLabel);
            } else {
                for (Database.Order order : orders) {
                    JPanel orderCard = new JPanel();
                    orderCard.setLayout(new BoxLayout(orderCard, BoxLayout.Y_AXIS));
                    orderCard.setBackground(Color.WHITE);
                    orderCard.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.GRAY), BorderFactory.createEmptyBorder(15, 20, 15, 20)));

                    JLabel orderNumber = new JLabel("Order #" + order.orderId);
                    JLabel date = new JLabel("Date: " + order.orderDate);
                    JLabel total = new JLabel(String.format("Total: $%.2f", order.orderTotal));
                    JLabel status = new JLabel("Status: " + order.orderStatus);
                    JLabel address = new JLabel("Address: " + order.address);
                    JLabel payment = new JLabel("Payment: " + order.paymentMethod);

                    orderNumber.setFont(new Font("SansSerif", Font.BOLD, 20));
                    orderCard.add(orderNumber);
                    orderCard.add(Box.createVerticalStrut(8));
                    orderCard.add(date);
                    orderCard.add(total);
                    orderCard.add(status);
                    orderCard.add(address);
                    orderCard.add(payment);

                    JLabel itemsTitle = new JLabel("Products purchased: ");
                    itemsTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
                    orderCard.add(Box.createVerticalStrut(8));
                    orderCard.add(itemsTitle);

                    List<Database.OrderItem> purchasedItems = Database.loadOrderItems(order.orderId);
                    if (purchasedItems.isEmpty()) {
                        orderCard.add(new JLabel("No product details saved for this order."));
                    } else {
                        for (Database.OrderItem item : purchasedItems) {
                            JLabel itemLabel = new JLabel("• " + item.itemName + " | Quantity: " + item.quantity + " | Each: $" + String.format("%.2f", item.unitPrice));
                            orderCard.add(itemLabel);
                        }
                    }
                    orderCard.setAlignmentX(Component.CENTER_ALIGNMENT);
                    orderCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
                    ordersPanel.add(Box.createVerticalStrut(15));
                    ordersPanel.add(orderCard);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load order history: " + ex.getMessage());
        }

        ordersPanel.revalidate();
        ordersPanel.repaint();
    }
}
