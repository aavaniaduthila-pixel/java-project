import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

abstract class Payment {
    double amount;
    String details;

    Payment(double amount, String details) {
        this.amount = amount;
        this.details = details;
    }

    abstract void processPayment(Connection conn);
}

class CreditCardPayment extends Payment {
    CreditCardPayment(double amount, String cardNumber) {
        super(amount, "Card Number: " + cardNumber);
    }

    @Override
    void processPayment(Connection conn) {
        System.out.println("Processing Credit Card Payment of ₹" + amount);
        saveToDatabase(conn, "Credit Card", details);
    }

    void saveToDatabase(Connection conn, String method, String details) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO payments(method, amount, details) VALUES (?, ?, ?)"
            );
            ps.setString(1, method);
            ps.setDouble(2, amount);
            ps.setString(3, details);
            ps.executeUpdate();
            ps.close();
            JOptionPane.showMessageDialog(null, "Credit Card Payment Saved Successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

class PayPalPayment extends Payment {
    PayPalPayment(double amount, String email) {
        super(amount, "PayPal Email: " + email);
    }

    @Override
    void processPayment(Connection conn) {
        System.out.println("Processing PayPal Payment of ₹" + amount);
        saveToDatabase(conn, "PayPal", details);
    }

    void saveToDatabase(Connection conn, String method, String details) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO payments(method, amount, details) VALUES (?, ?, ?)"
            );
            ps.setString(1, method);
            ps.setDouble(2, amount);
            ps.setString(3, details);
            ps.executeUpdate();
            ps.close();
            JOptionPane.showMessageDialog(null, "PayPal Payment Saved Successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

class BankTransferPayment extends Payment {
    BankTransferPayment(double amount, String accountNumber) {
        super(amount, "Account Number: " + accountNumber);
    }

    @Override
    void processPayment(Connection conn) {
        System.out.println("Processing Bank Transfer Payment of ₹" + amount);
        saveToDatabase(conn, "Bank Transfer", details);
    }

    void saveToDatabase(Connection conn, String method, String details) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO payments(method, amount, details) VALUES (?, ?, ?)"
            );
            ps.setString(1, method);
            ps.setDouble(2, amount);
            ps.setString(3, details);
            ps.executeUpdate();
            ps.close();
            JOptionPane.showMessageDialog(null, "Bank Transfer Payment Saved Successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

public class PaymentSystemGUI extends JFrame implements ActionListener {
    JComboBox<String> paymentMethods;
    JTextField amountField, detailField;
    JButton processBtn;
    Connection conn;

    PaymentSystemGUI() {
        connectDatabase();

        setTitle("Online Payment Processing System");
        setSize(500, 350);
        setLayout(new GridLayout(5, 2, 10, 10));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel methodLabel = new JLabel("Select Payment Method:");
        paymentMethods = new JComboBox<>(new String[]{"Credit Card", "PayPal", "Bank Transfer"});

        JLabel amountLabel = new JLabel("Enter Amount (₹):");
        amountField = new JTextField();

        JLabel detailLabel = new JLabel("Enter Details:");
        detailField = new JTextField();

        processBtn = new JButton("Process Payment");
        processBtn.addActionListener(this);

        add(methodLabel); add(paymentMethods);
        add(amountLabel); add(amountField);
        add(detailLabel); add(detailField);
        add(new JLabel("")); add(processBtn);

        setVisible(true);
    }

    void connectDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/payment_system",
                    "root",
                    "amenzaki@2006"
            );
            System.out.println("Connected to MySQL Database.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Connection Failed!");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String method = (String) paymentMethods.getSelectedItem();
        double amount;
        try {
            amount = Double.parseDouble(amountField.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount entered!");
            return;
        }
        String detail = detailField.getText();

        Payment payment = null;
        switch (method) {
            case "Credit Card":
                payment = new CreditCardPayment(amount, detail);
                break;
            case "PayPal":
                payment = new PayPalPayment(amount, detail);
                break;
            case "Bank Transfer":
                payment = new BankTransferPayment(amount, detail);
                break;
        }

        if (payment != null) {
            payment.processPayment(conn);
        }
    }

    public static void main(String[] args) {
        new PaymentSystemGUI();
    }
}
