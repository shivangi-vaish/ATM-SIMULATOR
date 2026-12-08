package com.atm.ui;

import com.atm.model.Account;
import com.atm.service.ATMException;
import com.atm.service.ATMService;
import com.atm.util.Money;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;

/** Screen 2: main menu shown after a successful login. */
public class MenuFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String[] FAST_CASH = {"500", "1000", "2000", "5000", "10000"};

    private final ATMService service = new ATMService();
    private final Account account;

    public MenuFrame(Account account) {
        super(UIStyle.BANK_NAME + " - Main Menu");
        this.account = account;
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { logout(); }
        });

        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(UIStyle.BG);
        root.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setOpaque(false);
        header.add(UIStyle.label("Welcome, " + account.getHolderName(), UIStyle.TITLE, UIStyle.TEXT));
        header.add(UIStyle.label("Card " + account.getMaskedCardNumber()
                + "    |    A/C " + account.getAccountNumber(), UIStyle.SUBTITLE, UIStyle.MUTED));
        root.add(header, BorderLayout.NORTH);

        JButton depositBtn = UIStyle.button("Deposit", UIStyle.ACCENT);
        JButton withdrawBtn = UIStyle.button("Withdraw", UIStyle.ACCENT);
        JButton fastCashBtn = UIStyle.button("Fast Cash", UIStyle.ACCENT);
        JButton balanceBtn = UIStyle.button("Balance Enquiry", UIStyle.ACCENT);
        JButton statementBtn = UIStyle.button("Mini Statement", UIStyle.ACCENT);
        JButton pinBtn = UIStyle.button("Change PIN", UIStyle.ACCENT);

        JPanel grid = new JPanel(new GridLayout(3, 2, 14, 14));
        grid.setOpaque(false);
        grid.add(depositBtn);
        grid.add(withdrawBtn);
        grid.add(fastCashBtn);
        grid.add(balanceBtn);
        grid.add(statementBtn);
        grid.add(pinBtn);
        grid.setPreferredSize(new Dimension(520, 230));
        root.add(grid, BorderLayout.CENTER);

        JButton logoutBtn = UIStyle.button("Logout", UIStyle.DANGER);
        root.add(logoutBtn, BorderLayout.SOUTH);

        depositBtn.addActionListener(e -> new AmountDialog(this, account, AmountDialog.Mode.DEPOSIT).setVisible(true));
        withdrawBtn.addActionListener(e -> new AmountDialog(this, account, AmountDialog.Mode.WITHDRAW).setVisible(true));
        fastCashBtn.addActionListener(e -> fastCash());
        balanceBtn.addActionListener(e -> showBalance());
        statementBtn.addActionListener(e -> new MiniStatementDialog(this, account).setVisible(true));
        pinBtn.addActionListener(e -> new ChangePinDialog(this, account).setVisible(true));
        logoutBtn.addActionListener(e -> logout());

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    private void showBalance() {
        try {
            BigDecimal balance = service.getBalance(account.getCardNumber());
            UIStyle.showInfo(this, "Balance Enquiry", "Available balance: " + Money.format(balance));
        } catch (ATMException ex) {
            UIStyle.showError(this, ex);
        }
    }

    private void fastCash() {
        String choice = (String) JOptionPane.showInputDialog(this, "Select amount to withdraw (Rs.)",
                "Fast Cash", JOptionPane.QUESTION_MESSAGE, null, FAST_CASH, FAST_CASH[0]);
        if (choice == null) {
            return; // cancelled
        }
        try {
            BigDecimal newBalance = service.withdraw(account.getCardNumber(), choice);
            UIStyle.showInfo(this, "Fast Cash", "Please collect your cash: Rs. " + choice
                    + "\nAvailable balance: " + Money.format(newBalance));
        } catch (ATMException ex) {
            UIStyle.showError(this, ex);
        }
    }

    private void logout() {
        int answer = JOptionPane.showConfirmDialog(this, "Do you want to logout?", "Logout",
                JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
