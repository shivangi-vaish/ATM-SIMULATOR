package com.atm.ui;

import com.atm.model.Account;
import com.atm.service.ATMException;
import com.atm.service.ATMService;
import com.atm.util.Money;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;

/** One dialog reused for both Deposit and Withdraw. */
public class AmountDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    public enum Mode { DEPOSIT, WITHDRAW }

    private final ATMService service = new ATMService();
    private final Account account;
    private final Mode mode;
    private final JTextField amountField = UIStyle.digitField(6);

    public AmountDialog(JFrame owner, Account account, Mode mode) {
        super(owner, mode == Mode.DEPOSIT ? "Cash Deposit" : "Cash Withdrawal", true); // modal
        this.account = account;
        this.mode = mode;

        BigDecimal max = mode == Mode.DEPOSIT ? ATMService.MAX_DEPOSIT_PER_TXN : ATMService.MAX_WITHDRAWAL_PER_TXN;
        String rules = "Multiples of Rs. 100 only  |  Max " + Money.format(max) + " per transaction";

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UIStyle.BG);
        root.setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));

        JPanel top = new JPanel(new GridLayout(3, 1, 0, 6));
        top.setOpaque(false);
        top.add(UIStyle.label(mode == Mode.DEPOSIT ? "Enter amount to deposit" : "Enter amount to withdraw",
                UIStyle.LABEL, UIStyle.TEXT));
        top.add(UIStyle.label(rules, UIStyle.SUBTITLE, UIStyle.MUTED));
        top.add(amountField);
        root.add(top, BorderLayout.NORTH);

        // quick-amount buttons fill the field for the user
        JPanel quick = new JPanel(new GridLayout(1, 4, 8, 0));
        quick.setOpaque(false);
        for (String amt : new String[]{"500", "1000", "2000", "5000"}) {
            JButton b = UIStyle.button(amt, UIStyle.NEUTRAL);
            b.addActionListener(e -> amountField.setText(amt));
            quick.add(b);
        }
        root.add(quick, BorderLayout.CENTER);

        JButton confirm = UIStyle.button("Confirm", UIStyle.ACCENT);
        JButton cancel = UIStyle.button("Cancel", UIStyle.DANGER);
        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setOpaque(false);
        actions.add(confirm);
        actions.add(cancel);
        root.add(actions, BorderLayout.SOUTH);

        confirm.addActionListener(e -> submit());
        amountField.addActionListener(e -> submit());
        cancel.addActionListener(e -> dispose());

        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void submit() {
        String amount = amountField.getText().trim();
        try {
            BigDecimal newBalance;
            String message;
            if (mode == Mode.DEPOSIT) {
                newBalance = service.deposit(account.getCardNumber(), amount);
                message = "Rs. " + amount + " deposited successfully.";
            } else {
                newBalance = service.withdraw(account.getCardNumber(), amount);
                message = "Please collect your cash: Rs. " + amount;
            }
            UIStyle.showInfo(this, "Success", message + "\nAvailable balance: " + Money.format(newBalance));
            dispose();
        } catch (ATMException ex) {
            UIStyle.showError(this, ex);
            amountField.requestFocusInWindow();
            amountField.selectAll();
        }
    }
}
