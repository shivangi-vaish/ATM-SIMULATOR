package com.atm.ui;

import com.atm.service.ATMException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Shared colours, fonts and small factory methods so every screen looks the same. */
public final class UIStyle {

    public static final String BANK_NAME = "JavaBank ATM";

    public static final Color BG = new Color(14, 30, 64);
    public static final Color CARD = new Color(25, 47, 95);
    public static final Color ACCENT = new Color(0, 166, 147);
    public static final Color ACCENT_DARK = new Color(0, 130, 115);
    public static final Color DANGER = new Color(196, 64, 64);
    public static final Color NEUTRAL = new Color(70, 92, 140);
    public static final Color TEXT = Color.WHITE;
    public static final Color MUTED = new Color(175, 192, 222);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 26);
    public static final Font SUBTITLE = new Font("SansSerif", Font.PLAIN, 15);
    public static final Font LABEL = new Font("SansSerif", Font.BOLD, 15);
    public static final Font INPUT = new Font("Monospaced", Font.BOLD, 20);
    public static final Font BUTTON = new Font("SansSerif", Font.BOLD, 15);

    private UIStyle() {
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** Flat coloured button with a hover effect. */
    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(BUTTON);
        b.setForeground(TEXT);
        b.setBackground(bg);
        b.setContentAreaFilled(false); // must come BEFORE setOpaque(true)
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(bg.brighter()); }
            @Override public void mouseExited(MouseEvent e)  { b.setBackground(bg); }
        });
        return b;
    }

    public static JTextField digitField(int maxDigits) {
        JTextField f = new JTextField(maxDigits);
        styleField(f, maxDigits);
        return f;
    }

    public static JPasswordField pinField() {
        JPasswordField f = new JPasswordField(4);
        f.setEchoChar('\u25CF');
        styleField(f, 4);
        return f;
    }

    private static void styleField(JTextField f, int maxDigits) {
        f.setFont(INPUT);
        f.setHorizontalAlignment(JTextField.CENTER);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT, 2),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        ((AbstractDocument) f.getDocument()).setDocumentFilter(new DigitsOnlyFilter(maxDigits));
    }

    public static void showInfo(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, ATMException e) {
        if (e.getCause() != null) {
            e.getCause().printStackTrace(); // technical detail goes to the console, not the user
        }
        JOptionPane.showMessageDialog(parent, e.getMessage(), "Transaction Failed", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Input validation at the keyboard level: the field only accepts digits
     * and never more than maxLength characters (e.g. 16 for card, 4 for PIN).
     */
    static class DigitsOnlyFilter extends DocumentFilter {
        private final int maxLength;

        DigitsOnlyFilter(int maxLength) {
            this.maxLength = maxLength;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, text, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            if (text == null) {
                return;
            }
            String digits = text.replaceAll("\\D", "");
            int allowed = maxLength - (fb.getDocument().getLength() - length);
            if (allowed <= 0) {
                return;
            }
            if (digits.length() > allowed) {
                digits = digits.substring(0, allowed);
            }
            super.replace(fb, offset, length, digits, attrs);
        }
    }
}
