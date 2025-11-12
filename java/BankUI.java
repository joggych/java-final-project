import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

abstract class Account {
    protected String accountHolder;
    protected int accountNumber;
    protected double balance;

    public Account(String name, int accNo, double bal) {
        accountHolder = name;
        accountNumber = accNo;
        balance = bal;
    }

    public void deposit(double amt) {
        balance += amt;
    }

    public abstract void withdraw(double amt);

    public abstract String display();
}

class SavingsAccount extends Account {
    private double interestRate = 0.05;

    public SavingsAccount(String name, int accNo, double bal) {
        super(name, accNo, bal);
    }

    public void applyInterest() {
        balance += balance * interestRate;
    }

    public void withdraw(double amt) {
        if (balance - amt >= 500)
            balance -= amt;
    }

    public String display() {
        return "Type: Savings\nName: " + accountHolder + "\nNo: " + accountNumber + "\nBal: " + balance;
    }
}

class CurrentAccount extends Account {
    private double overdraftLimit = 1000;

    public CurrentAccount(String name, int accNo, double bal) {
        super(name, accNo, bal);
    }

    public void withdraw(double amt) {
        if (balance + overdraftLimit >= amt)
            balance -= amt;
    }

    public String display() {
        return "Type: Current\nName: " + accountHolder + "\nNo: " + accountNumber + "\nBal: " + balance;
    }
}

public class BankUI {
    private JFrame frame;
    private JTextField nameField, amountField, accNoField;
    private JComboBox<String> accTypeBox, actionBox;
    private JTextArea output;
    private static int accCounter = 1001;
    private Map<Integer, Account> accounts = new HashMap<>();

    public BankUI() {
        frame = new JFrame("Banking System");
        frame.setSize(400, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(10, 1));

        nameField = new JTextField();
        amountField = new JTextField();
        accNoField = new JTextField();
        accTypeBox = new JComboBox<>(new String[]{"Savings", "Current"});
        actionBox = new JComboBox<>(new String[]{"Create Account", "Deposit", "Withdraw", "Display", "Apply Interest"});
        output = new JTextArea(5, 20);
        output.setEditable(false);

        JButton runButton = new JButton("Submit");

        frame.add(new JLabel("Name:"));
        frame.add(nameField);

        frame.add(new JLabel("Amount:"));
        frame.add(amountField);

        frame.add(new JLabel("Account Number (for operations):"));
        frame.add(accNoField);

        frame.add(new JLabel("Account Type:"));
        frame.add(accTypeBox);

        frame.add(new JLabel("Action:"));
        frame.add(actionBox);

        frame.add(runButton);
        frame.add(new JScrollPane(output));

        runButton.addActionListener(e -> handleAction());

        frame.setVisible(true);
    }

    private void handleAction() {
        String name = nameField.getText().trim();
        String amtText = amountField.getText().trim();
        String accNoText = accNoField.getText().trim();
        String type = (String) accTypeBox.getSelectedItem();
        String action = (String) actionBox.getSelectedItem();

        try {
            switch (action) {
                case "Create Account" -> {
                    double amount = Double.parseDouble(amtText);
                    Account acc;
                    if ("Savings".equals(type))
                        acc = new SavingsAccount(name, accCounter, amount);
                    else
                        acc = new CurrentAccount(name, accCounter, amount);
                    accounts.put(accCounter, acc);
                    output.setText("Account created. Number: " + accCounter);
                    accCounter++;
                }
                case "Deposit" -> {
                    int accNo = Integer.parseInt(accNoText);
                    double amt = Double.parseDouble(amtText);
                    Account acc = accounts.get(accNo);
                    if (acc != null) {
                        acc.deposit(amt);
                        output.setText("Deposited " + amt + " to account " + accNo);
                    } else output.setText("Account not found.");
                }
                case "Withdraw" -> {
                    int accNo = Integer.parseInt(accNoText);
                    double amt = Double.parseDouble(amtText);
                    Account acc = accounts.get(accNo);
                    if (acc != null) {
                        acc.withdraw(amt);
                        output.setText("Withdrawn " + amt + " from account " + accNo);
                    } else output.setText("Account not found.");
                }
                case "Display" -> {
                    int accNo = Integer.parseInt(accNoText);
                    Account acc = accounts.get(accNo);
                    if (acc != null)
                        output.setText(acc.display());
                    else
                        output.setText("Account not found.");
                }
                case "Apply Interest" -> {
                    int accNo = Integer.parseInt(accNoText);
                    Account acc = accounts.get(accNo);
                    if (acc instanceof SavingsAccount sa) {
                        sa.applyInterest();
                        output.setText("Interest applied to account " + accNo);
                    } else if (acc != null)
                        output.setText("Only for Savings Account.");
                    else
                        output.setText("Account not found.");
                }
            }
        } catch (Exception ex) {
            output.setText("Error: " + ex.getMessage());
        }
    }
    public static void main(String[] args) {
        new BankUI();
    }
}