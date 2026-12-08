package com.atm.ui;

import com.atm.model.Account;
import com.atm.model.Transaction;
import com.atm.model.TransactionType;
import com.atm.service.ATMException;
import com.atm.service.ATMService;
import com.atm.util.Money;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Shows the last 10 deposits / withdrawals in a table. */
public class MiniStatementDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public MiniStatementDialog(JFrame owner, Account account) {
        super(owner, "Mini Statement", true);

        String[] columns = {"Date & Time", "Type", "Amount", "Balance"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        BigDecimal currentBalance = null;
        try {
            ATMService service = new ATMService();
            List<Transaction> txns = service.getMiniStatement(account.getCardNumber());
            for (Transaction t : txns) {
                boolean credit = t.getType() == TransactionType.DEPOSIT;
                model.addRow(new Object[]{
                        t.getTime().format(FMT),
                        credit ? "Deposit (Cr)" : "Withdrawal (Dr)",
                        (credit ? "+ " : "- ") + Money.format(t.getAmount()),
                        Money.format(t.getBalanceAfter())});
            }
            currentBalance = service.getBalance(account.getCardNumber());
        } catch (ATMException ex) {
            UIStyle.showError(owner, ex);
        }

        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(UIStyle.LABEL);
        table.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(DefaultTableCellRenderer.RIGHT);
        table.getColumnModel().getColumn(2).setCellRenderer(right);
        table.getColumnModel().getColumn(3).setCellRenderer(right);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(600, 300));
        scroll.getViewport().setBackground(java.awt.Color.WHITE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UIStyle.BG);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        root.add(UIStyle.label("Last " + ATMService.MINI_STATEMENT_SIZE + " transactions  -  "
                + account.getMaskedCardNumber(), UIStyle.LABEL, UIStyle.TEXT), BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        if (currentBalance != null) {
            bottom.add(UIStyle.label("Available balance: " + Money.format(currentBalance),
                    UIStyle.LABEL, UIStyle.TEXT), BorderLayout.WEST);
        }
        JButton close = UIStyle.button("Close", UIStyle.NEUTRAL);
        close.addActionListener(e -> dispose());
        bottom.add(close, BorderLayout.EAST);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
    }
}
