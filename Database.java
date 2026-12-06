import java.sql.*;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Database {
    private static final String URL = "jdbc:sqlite:shopping_list_app.db";
    private static final int HASH_ITERATIONS = 210000;
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    public static class Account {
        public int id;
        public String name;
        public String email;
        public Account(int id, String name, String email){
            this.id = id;
            this.name = name;
            this.email = email;
        }
    }

    public static class SavedEntry {
        public int id;
        public String label;
        public SavedEntry(int id, String label){
            this.id = id;
            this.label = label;
        }
    }

    public static class ShoppingItem{
        public int id;
        public String name;
        public boolean purchased;

        public ShoppingItem(int id, String name, boolean purchased){
            this.id = id;
            this.name = name;
            this.purchased = purchased;
        }
    }

    public static class Order{
        public int orderId;
        public String customerName;
        public String address;
        public String paymentMethod;
        public double orderTotal;
        public String orderStatus;
        public String orderDate;

        public Order(int orderId, String customerName, String address, String paymentMethod, double orderTotal, String orderStatus, String orderDate) {
            this.orderId = orderId;
            this.customerName = customerName;
            this.address = address;
            this.paymentMethod = paymentMethod;
            this.orderTotal = orderTotal;
            this.orderStatus = orderStatus;
            this.orderDate = orderDate;
        }
    }

    public static class OrderItem{
        public String itemName;
        public int quantity;
        public double unitPrice;

        public OrderItem(String itemName, int quantity, double unitPrice){
            this.itemName = itemName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }
    }

    private static Connection connect() throws SQLException {
        Connection connection = DriverManager.getConnection(URL);
        try(Statement statement = connection.createStatement()){
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    public static void initialize() throws SQLException {
        System.out.println("Initializing database..."); 
        try(Connection connection = connect();
            Statement statement = connection.createStatement()){
                System.out.println("Connected to the user database.");
                statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users (" +
                    "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "email TEXT NOT NULL UNIQUE, " +
                    "password_hash TEXT NOT NULL)"
                );
                
                System.out.println("Connected to the shopping list database.");
                statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS shopping_lists (" +
                    "list_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER NOT NULL, " +
                    "item_name TEXT NOT NULL, " +
                    "created_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE)"
                );

                System.out.println("Connected to the shopping items database.");
                statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS shopping_items (" +
                    "item_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "list_id INTEGER NOT NULL, " +
                    "item_name TEXT NOT NULL, " +
                    "quantity INTEGER NOT NULL DEFAULT 1 CHECK (quantity > 0), " +
                    "is_purchased INTEGER NOT NULL DEFAULT 0 CHECK(is_purchased IN (0, 1)), " +
                    "FOREIGN KEY (list_id) REFERENCES shopping_lists(list_id) ON DELETE CASCADE)"
                );

                System.out.println("Connected to the saved addresses database.");
                statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS saved_addresses (" +
                    "address_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER NOT NULL, " +
                    "address_line1 TEXT NOT NULL, " +
                    "address_line2 TEXT, " +
                    "city TEXT NOT NULL, " +
                    "state TEXT NOT NULL, " +
                    "postal_code TEXT NOT NULL, " +
                    "country TEXT NOT NULL, " +
                    "address_text TEXT, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE)"
                );

                System.out.println("Connected to the saved payment methods database.");
                statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS saved_payment_methods (" +
                    "payment_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER NOT NULL, " +
                    "payment_label TEXT, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE)"
                );

                System.out.println("Connected to the orders database.");
                statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS orders (" +
                    "order_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER NOT NULL, " +
                    "customer_name TEXT NOT NULL, " +
                    "address TEXT NOT NULL, " +
                    "payment_method TEXT NOT NULL, " +
                    "order_total NUMERIC(10, 2) NOT NULL, " +
                    "order_status TEXT NOT NULL DEFAULT 'Placed' " +
                    "CHECK(order_status IN ('Placed', 'Processing', 'Shipped', 'Delivered')), " +
                    "order_date TEXT DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE)"
                );

                System.out.println("Connected to the order items database.");
                statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS order_items (" +
                    "order_item_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "order_id INTEGER NOT NULL, " +
                    "item_name TEXT NOT NULL, " +
                    "quantity INTEGER NOT NULL CHECK(quantity > 0), " +
                    "unit_price NUMERIC(10, 2) NOT NULL, " +
                    "FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE)"
                );
        }
        System.out.println("Database connected successfully.");
    }

    public static int getOrCreateShoppingList(int userId) throws SQLException{
        String selectSQL = "SELECT list_id FROM shopping_lists WHERE user_id = ? ORDER BY list_id DESC LIMIT 1";

        try (
            Connection connection = connect();
            PreparedStatement select = connection.prepareStatement(selectSQL)){
                select.setInt(1, userId);
                try (
                    ResultSet result = select.executeQuery()){
                    if (result.next()){
                        return result.getInt("list_id");
                    }
                }

                String insertSQL = "INSERT INTO shopping_lists (user_id, item_name) VALUES (?, ?)";
                try (
                    PreparedStatement insert = connection.prepareStatement(insertSQL)){
                    insert.setInt(1, userId);
                    insert.setString(2, "Default Item");
                    insert.executeUpdate();
                }
                    
                try (
                    Statement statement = connection.createStatement();
                    ResultSet result = statement.executeQuery("SELECT last_insert_rowid()")){
                        if (result.next()){
                            return result.getInt(1);
                        }
                }
                
        }

        throw new SQLException("Could not create shopping list.");
    }

    public static List<ShoppingItem> loadShoppingItems(int userId, int listId) throws SQLException{
        List<ShoppingItem> items = new ArrayList<>();
        String sql = "SELECT shopping_items.item_id, shopping_items.item_name, shopping_items.is_purchased FROM shopping_items JOIN shopping_lists ON shopping_items.list_id  = shopping_lists.list_id WHERE shopping_lists.user_id = ? AND shopping_lists.list_id = ?";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setInt(1, userId);
                statement.setInt(2, listId);
                try (
                    ResultSet result = statement.executeQuery()){
                        while (result.next()){
                            items.add(new ShoppingItem(result.getInt("item_id"), result.getString("item_name"), result.getInt("is_purchased") == 1));
                        }
                }
        }
        return items;
    }

    public static void addShoppingItem(int userId, int listId, String itemName) throws SQLException{
        String sql = "UPDATE shopping_items SET is_purchased = ? WHERE item_id = ? AND list_id IN (SELECT list_id FROM shopping_lists WHERE user_id = ?)";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setString(1, itemName.trim());
                statement.setInt(2, listId);
                statement.setInt(3, userId);
                if (statement.executeUpdate() == 0){
                    throw new SQLException("Shopping list not found.");
                }
        }
    }

    public static void setShoppingItemPurchased(int userId, int itemId, boolean purchased) throws SQLException{
        String sql = "UPDATE shopping_items SET is_purchased = ? WHERE item_id = ? AND list_id IN (SELECT list_id FROM shopping_lists WHERE user_id = ?)";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setInt(1, purchased ? 1 : 0);
                statement.setInt(2, itemId);
                statement.setInt(3, userId);
                statement.executeUpdate();
        }
    }

    public static void removeShoppingItem(int userId, int itemId) throws SQLException{
        String sql = "DELETE FROM shopping_items WHERE item_id = ? AND list_id IN (SELECT list_id FROM shopping_lists WHERE user_id = ?)";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setInt(1, itemId);
                statement.setInt(2, userId);
                statement.executeUpdate();
        }
    }

    public static void clearShoppingItems(int userId, int listId) throws SQLException{
        String sql = "DELETE FROM shopping_items WHERE list_id = ? AND EXISTS (SELECT 1 FROM shopping_lists WHERE list_id = ? AND user_id = ?)";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setInt(1, listId);
                statement.setInt(2, listId);
                statement.setInt(3, userId);
                statement.executeUpdate();
        }
    }

    public static void shutdown() {
        // Connections close automatically
    }

    private static String hashPassword(char[] password) throws SQLException {
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(password, salt, HASH_ITERATIONS, HASH_LENGTH);
        try {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return "pbkdf2$" + HASH_ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new SQLException("Error hashing password", e);
        } finally {
            spec.clearPassword(); 
        }
    }

    private static boolean verifyPassword(char[] password, String storedHash) throws SQLException {
        try {
            String[] parts = storedHash.split("\\$");
            if(parts.length != 4 || !parts[0].equals("pbkdf2")) {
                return false;
            }
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, expectedHash.length * 8);

            try {
                SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
                byte[] actualHash = factory.generateSecret(spec).getEncoded();
                return java.security.MessageDigest.isEqual(expectedHash, actualHash);
            } finally {
                spec.clearPassword();
            }
        } catch (Exception e) {
                throw new SQLException("Error verifying password", e);
        }
    }

    public static Account signUp(String name, String email, char[] password) throws SQLException {
        if (name == null || name.trim().isEmpty()){
            throw new IllegalArgumentException("Please enter your name.");
        }
        if (email == null || email.trim().isEmpty()){
            throw new IllegalArgumentException("Please enter your email.");
        }
        if (password == null || password.length < 8){
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }

        String cleanName = name.trim();
        String cleanEmail = email.trim().toLowerCase();
        String passwordHash = hashPassword(password);
        String sql = "INSERT INTO users (name, email, password_hash) VALUES (?, ?, ?)";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setString(1, cleanName);
                statement.setString(2, cleanEmail);
                statement.setString(3, passwordHash);
                statement.executeUpdate();
                try (
                    Statement idStatement = connection.createStatement();
                    ResultSet result = idStatement.executeQuery("SELECT last_insert_rowid()")
                ){
                    if (result.next()){
                        return new Account(result.getInt(1), cleanName, cleanEmail);
                    }                    
                }
        }

        throw new SQLException("Could not create account.");
    }

    public static Account logIn(String email, char[] password) throws SQLException {
        if (email == null || password == null){
            return null;
        }

        String sql = "SELECT user_id, name, email, password_hash FROM users WHERE email = ?";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setString(1, email.trim().toLowerCase());
                try (
                    ResultSet result = statement.executeQuery()){
                        if (result.next()){
                            String storedHash = result.getString("password_hash");
                            if (verifyPassword(password, storedHash)){
                                return new Account(
                                    result.getInt("user_id"),
                                    result.getString("name"),
                                    result.getString("email")
                                );
                            }
                        }
                }
        }
        return null;
    }

    public static List<SavedEntry> loadAddresses(int userId) throws SQLException {
        List<SavedEntry> addresses = new ArrayList<>();
        String sql = "SELECT address_id, address_text FROM saved_addresses WHERE user_id = ?";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setInt(1, userId);
                try (
                    ResultSet result = statement.executeQuery()){
                        while (result.next()){
                            addresses.add(new SavedEntry(
                                result.getInt("address_id"),
                                result.getString("address_text")
                            ));
                        }
                }
        }
        return addresses;
    }

    public static List<SavedEntry> loadPaymentLabels(int userId) throws SQLException {
        List<SavedEntry> payments = new ArrayList<>();
        String sql = "SELECT payment_id, payment_label FROM saved_payment_methods WHERE user_id = ?";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setInt(1, userId);
                try (
                    ResultSet result = statement.executeQuery()){
                        while (result.next()){
                            payments.add(new SavedEntry(
                                result.getInt("payment_id"),
                                result.getString("payment_label")
                            ));
                        }
                }
        }
        return payments;
    }

    public static void addAddress(int userId, String address) throws SQLException {
        if (address == null || address.trim().isEmpty()){
            throw new SQLException("Please enter an address.");
        }

        String[] parts = address.split(",", 4);
        if (parts.length != 4){
            throw new SQLException("Address must include street, city, state, and zip code.");
        }

        String street = parts[0].trim();
        String city = parts[1].trim();
        String state = parts[2].trim();
        String zip = parts[3].trim();

        if (street.isEmpty() || city.isEmpty() || state.isEmpty() || zip.isEmpty()){
            throw new SQLException("Please complete all address fields.");
        }

        String sql = "INSERT INTO saved_addresses (user_id, address_line1, city, state, postal_code, country, address_text) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setInt(1, userId);
                statement.setString(2, street);
                statement.setString(3, city);
                statement.setString(4, state);
                statement.setString(5, zip);
                statement.setString(6, "USA");
                statement.setString(7, address.trim());
                statement.executeUpdate();
        }
    }

    public static void addPaymentLabel(int userId, String label) throws SQLException {
        if (label == null || label.trim().isEmpty()){
            throw new SQLException("Please enter a payment label.");
        }

        String sql = "INSERT INTO saved_payment_methods (user_id, payment_label) VALUES (?, ?)";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setInt(1, userId);
                statement.setString(2, label.trim());
                statement.executeUpdate();
        }
    }

    public static void removeAddress(int userId, int addressId) throws SQLException {
        String sql = "DELETE FROM saved_addresses WHERE user_id = ? AND address_id = ?";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setInt(1, userId);
                statement.setInt(2, addressId);
                statement.executeUpdate();
        }
    }

    public static void removePaymentLabel(int userId, int paymentId) throws SQLException {
        String sql = "DELETE FROM saved_payment_methods WHERE user_id = ? AND payment_id = ?";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setInt(1, userId);
                statement.setInt(2, paymentId);
                statement.executeUpdate();
        }
    }

    public static int saveOrder(int userId, String customerName, String address, String paymentMethod, double orderTotal) throws SQLException {
        String sql = "INSERT INTO orders (user_id, customer_name, address, payment_method, order_total, order_status) VALUES (?, ?, ?, ?, ?, 'Placed')";

        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
        {
            statement.setInt(1, userId);
            statement.setString(2, customerName);
            statement.setString(3, address);
            statement.setString(4, paymentMethod);
            statement.setDouble(5, orderTotal);
            statement.executeUpdate();

            try (
                ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        throw new SQLException("Could not save the order");
    }

    public static void saveOrderItems(int orderId, Map<String, Integer> cart, Map<String, Double> prices) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, item_name, quantity, unit_price) VALUES (?, ?, ?, ?)";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)
        ){
            for (String itemName : cart.keySet()) {
                statement.setInt(1, orderId);
                statement.setString(2, itemName);
                statement.setInt(3, cart.get(itemName));
                statement.setDouble(4, prices.get(itemName));
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    public static void updateOrderStatus(int orderId, String newStatus) throws SQLException{
        String sql = "UPDATE orders SET order_status = ? WHERE order_id = ?";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)
        ){
            statement.setString(1, newStatus);
            statement.setInt(2, orderId);
            int rowsUpdated = statement.executeUpdate();
            if ( rowsUpdated == 0){
                throw new SQLException("Order not found");
            }
        }
    }

    public static String getOrderStatus(int orderId) throws SQLException {

        String sql = "SELECT order_status FROM orders WHERE order_id = ?";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)
        ){
            statement.setInt(1, orderId);
            try (
                ResultSet result = statement.executeQuery()){
                if (result.next()){
                    return result.getString("order_status");
                }
            }
        }

        throw new SQLException("Order not found.");
    }

    public static List<Order> loadOrders(int userId) throws SQLException{
        List<Order> orders = new ArrayList<>();

        String sql = "SELECT order_id, customer_name, address, payment_method, order_total, order_status, order_date FROM orders WHERE user_id = ? ORDER BY order_date DESC";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()){
                while (result.next()){
                    orders.add(new Order(result.getInt("order_id"), result.getString("customer_name"), 
                result.getString("address"), result.getString("payment_method"), result.getDouble("order_total"),
                result.getString("order_status"), result.getString("order_date")));
                }
            }
        }
        return orders;
    }

    public static List<OrderItem> loadOrderItems(int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT item_name, quantity, unit_price FROM order_items WHERE order_id = ?";
        try (
            Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(sql)
        ){
            statement.setInt(1, orderId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    items.add(new OrderItem(result.getString("item_name"), result.getInt("quantity"), result.getDouble("unit_price")));
                }
            }
        }
        return items;
    }
}
