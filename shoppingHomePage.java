import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class shoppingHomePage{
    public static void main(String args[]) {
        // Connect to the database
        try {
            Database.initialize();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                    "Database connection failed: " + ex.getMessage());
            return;
        }
        JFrame homeFrame = new JFrame("Shopping App Home Page");
        CardLayout pages = new CardLayout();
        JPanel mainPanel = new JPanel(pages);
        JPanel homePage = new JPanel(new BorderLayout());
        Map<String, Integer> cart = new HashMap<>();
        Map<String, Double> prices = new HashMap<>();
        JPanel shoppingList = new ShoppingList(pages, mainPanel);
        Checkout checkout = new Checkout(pages, mainPanel, cart, prices);
        ShoppingPage shoppingPage = new ShoppingPage(pages, mainPanel, cart, prices, checkout);
        checkout.setOnOrderCompleted(shoppingPage::resetCart);
        UserProfile userProfile = new UserProfile(pages, mainPanel);
        OrderHistory orderHistory = new OrderHistory(pages, mainPanel, -1);

        JLabel title = new JLabel("Shopping App");
        JButton editList = new JButton("Edit Shopping List");
        JButton goShop = new JButton("Go Shopping");
        JButton userP = new JButton("User Profile");
        JButton checkoutButton = new JButton("Checkout");
        JButton orderHistoryButton = new JButton("Order History");

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.add(editList);
        menu.add(Box.createVerticalStrut(20));
        menu.add(goShop);
        menu.add(Box.createVerticalStrut(20));
        menu.add(userP);
        menu.add(Box.createVerticalStrut(20));
        menu.add(checkoutButton);
        menu.add(Box.createVerticalStrut(20));
        menu.add(orderHistoryButton);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 150, 0);
        wrapper.add(menu, gbc);

        homePage.add(title, BorderLayout.NORTH);
        homePage.add(wrapper, BorderLayout.CENTER);

        homePage.setBackground(new Color(182, 214, 255));
        // Login and signup page
        AuthPage auth = new AuthPage(account -> {
            checkout.setCurrentUser(account);
            orderHistory.setUserId(account.id);
            userProfile.setCurrentUser(account);
            title.setText("Welcome, " + account.name + "!");
            pages.show(mainPanel, "Home");
        });


        mainPanel.add(auth, "Auth");
        mainPanel.add(homePage, "Home");
        mainPanel.add(shoppingList, "Shopping List");
        mainPanel.add(shoppingPage, "Shopping Page");
        mainPanel.add(userProfile, "User Profile");
        mainPanel.add(checkout, "Checkout");
        mainPanel.add(orderHistory, "Order History");
        // Button styling
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));

        JButton[] buttons = {editList, goShop, userP, checkoutButton, orderHistoryButton};
        for (JButton button : buttons){
            button.setPreferredSize(new Dimension(300, 65));
            button.setMaximumSize(new Dimension(300, 65));
            button.setMinimumSize(new Dimension(300, 65));
            button.setFont(new Font("SansSerif", Font.BOLD, 20));
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setIconTextGap(15);
            button.setMargin(new Insets(10, 20, 10, 20));
        }
        editList.setBackground(new Color(255, 182, 193));
        goShop.setBackground(new Color(100, 180, 120));
        userP.setBackground(new Color(224, 149, 251));
        checkoutButton.setBackground(new Color(255, 105, 180));
        orderHistoryButton.setBackground(new Color(255, 234, 140));
        editList.setIcon(loadIcon("icons/list-solid.png"));
        goShop.setIcon(loadIcon("icons/cart-shopping-solid.png"));
        userP.setIcon(loadIcon("icons/user-solid.png"));
        checkoutButton.setIcon(loadIcon("icons/credit-card-solid.png"));
        orderHistoryButton.setIcon(loadIcon("icons/truck-solid.png"));

        // Navigation
        editList.addActionListener(e -> {
            pages.show(mainPanel, "Shopping List");
        });
        goShop.addActionListener(e -> {
            pages.show(mainPanel, "Shopping Page");
        });
        userP.addActionListener(e -> {
            pages.show(mainPanel, "User Profile");
        });

        checkoutButton.addActionListener(e -> {
            pages.show(mainPanel, "Checkout");
        });
        orderHistoryButton.addActionListener(e -> {
            orderHistory.refreshOrders();
            pages.show(mainPanel, "Order History");
        });

        homeFrame.add(mainPanel);
        homeFrame.setSize(800, 700);
        homeFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        homeFrame.setLocationRelativeTo(null);
        homeFrame.setVisible(true);

        //pages.show(mainPanel, "Auth");
        homeFrame.setVisible(true);
    }

    private static ImageIcon loadIcon(String path) {
        ImageIcon icon = new ImageIcon(path);
        Image image = icon.getImage().getScaledInstance(32, 32, 
            Image.SCALE_SMOOTH
        );
        return new ImageIcon(image);
    }
}