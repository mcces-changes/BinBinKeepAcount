package org.first;

import javax.swing.*;
import java.awt.*;

public class AccountListCellRenderer extends JPanel implements ListCellRenderer<Account> {
    private JLabel iconLabel;
    private JLabel nameLabel;
    private JLabel balanceLabel;
    private JLabel infoLabel;

    public AccountListCellRenderer() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel leftPanel = new JPanel(new BorderLayout());
        iconLabel = new JLabel("💰");
        nameLabel = new JLabel();
        infoLabel = new JLabel();
        infoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        infoLabel.setForeground(Color.GRAY);

        JPanel nameInfoPanel = new JPanel(new BorderLayout());
        nameInfoPanel.add(nameLabel, BorderLayout.NORTH);
        nameInfoPanel.add(infoLabel, BorderLayout.SOUTH);

        leftPanel.add(iconLabel, BorderLayout.WEST);
        leftPanel.add(nameInfoPanel, BorderLayout.CENTER);

        balanceLabel = new JLabel();
        balanceLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));

        add(leftPanel, BorderLayout.WEST);
        add(balanceLabel, BorderLayout.EAST);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Account> list,
                                                  Account account, int index, boolean isSelected, boolean cellHasFocus) {

        nameLabel.setText(account.getName());
        balanceLabel.setText(String.format("¥%,.2f", account.getBalance()));
        infoLabel.setText("ID: " + account.getId().substring(0, 8) + "...    创建时间: " +
                account.getCreatedAt().toLocalDate().toString());

        if (isSelected) {
            setBackground(list.getSelectionBackground());
            nameLabel.setForeground(list.getSelectionForeground());
        } else {
            setBackground(list.getBackground());
            nameLabel.setForeground(list.getForeground());
        }

        return this;
    }
}

