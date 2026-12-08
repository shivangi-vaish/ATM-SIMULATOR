package com.atm.ui;

import com.atm.model.Account;
import com.atm.service.ATMException;
import com.atm.service.ATMService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/** Lets the logged-in user change their PIN. */
public class ChangePinDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final ATMService service = new ATMService();
    private final Account account;
    private final JPasswordField oldPin = UIStyle.pinField();
    private final JPasswordField newPin = UIStyle.pinField();
    private final JPasswordField confirmPin = UIStyle.pinField();

    public ChangePinDialog(JFrame owner, Account account) {
        super(owner, "Change PIN", true);
        this.account = account;

        JPanel form = new JPanel(new GridLayout(6, 1, 0, 6));
        form.setOpaque(false);
        form.add(UIStyle.label("Current PIN", UIStyle.LABEL, UIStyle.TEXT));
        form.add(oldPin);
        form.add(UIStyle.label("New PIN", UIStyle.LABEL, UIStyle.TEXT));
        form.add(newPin);
        form.add(UIStyle.label("Confirm New PIN", UIStyle.LABEL, UIStyle.TEXT));
        form.add(confirmPin);

        JButton save = UIStyle.button("Change PIN", UIStyle.ACCENT);
        JButton cancel = UIStyle.button("Cancel", UIStyle.DANGER);
        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setOpaque(false);
        actions.add(save);
        actions.add(cancel);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(UIStyle.BG);
        root.setBorder(BorderFactory.createEmptyBorder(22, 40, 22, 40));
        root.add(form, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);

        save.addActionListener(e -> submit());
        confirmPin.addActionListener(e -> submit());
        cancel.addActionListener(e -> dispose());

        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void submit() {
        try {
            service.changePin(account.getCardNumber(),
                    new String(oldPin.getPassword()),
                    new String(newPin.getPassword()),
                    new String(confirmPin.getPassword()));
            UIStyle.showInfo(this, "Success", "Your PIN has been changed successfully.");
            dispose();
        } catch (ATMException ex) {
            UIStyle.showError(this, ex);
            oldPin.setText("");
            newPin.setText("");
            confirmPin.setText("");
            oldPin.requestFocusInWindow();
        }
    }
}
