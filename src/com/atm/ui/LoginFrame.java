package com.atm.ui;

import com.atm.model.Account;
import com.atm.service.ATMException;
import com.atm.service.ATMService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Arrays;

/** Screen 1: card number + PIN authentication. */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final ATMService service = new ATMService();
    private final JTextField cardField = UIStyle.digitField(16);
    private final JPasswordField pinField = UIStyle.pinField();

    public LoginFrame() {
        super(UIStyle.BANK_NAME + " - Login");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UIStyle.BG);
        root.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);

        c.gridy = 0;
        root.add(centered(UIStyle.label(UIStyle.BANK_NAME, UIStyle.TITLE, UIStyle.TEXT)), c);
        c.gridy++;
        root.add(centered(UIStyle.label("Please insert your card and enter PIN", UIStyle.SUBTITLE, UIStyle.MUTED)), c);

        c.gridy++;
        c.insets = new Insets(22, 0, 4, 0);
        root.add(UIStyle.label("Card Number (16 digits)", UIStyle.LABEL, UIStyle.TEXT), c);
        c.gridy++;
        c.insets = new Insets(0, 0, 6, 0);
        root.add(cardField, c);

        c.gridy++;
        c.insets = new Insets(14, 0, 4, 0);
        root.add(UIStyle.label("PIN (4 digits)", UIStyle.LABEL, UIStyle.TEXT), c);
        c.gridy++;
        c.insets = new Insets(0, 0, 6, 0);
        root.add(pinField, c);

        JButton loginBtn = UIStyle.button("Login", UIStyle.ACCENT);
        JButton clearBtn = UIStyle.button("Clear", UIStyle.NEUTRAL);
        JButton exitBtn = UIStyle.button("Exit", UIStyle.DANGER);

        JPanel buttons = new JPanel(new GridLayout(1, 3, 10, 0));
        buttons.setOpaque(false);
        buttons.add(loginBtn);
        buttons.add(clearBtn);
        buttons.add(exitBtn);
        c.gridy++;
        c.insets = new Insets(24, 0, 0, 0);
        root.add(buttons, c);

        loginBtn.addActionListener(e -> doLogin());
        pinField.addActionListener(e -> doLogin());          // Enter key in PIN field
        cardField.addActionListener(e -> pinField.requestFocusInWindow());
        clearBtn.addActionListener(e -> clear());
        exitBtn.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(loginBtn);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        char[] pinChars = pinField.getPassword();
        String pin = new String(pinChars);
        Arrays.fill(pinChars, '0'); // wipe the PIN from memory
        try {
            Account account = service.login(cardField.getText().trim(), pin);
            dispose();
            new MenuFrame(account).setVisible(true);
        } catch (ATMException ex) {
            pinField.setText("");
            UIStyle.showError(this, ex);
            pinField.requestFocusInWindow();
        }
    }

    private void clear() {
        cardField.setText("");
        pinField.setText("");
        cardField.requestFocusInWindow();
    }

    private static JLabel centered(JLabel l) {
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }
}
